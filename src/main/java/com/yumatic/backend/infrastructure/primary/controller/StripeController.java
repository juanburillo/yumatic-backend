package com.yumatic.backend.infrastructure.primary.controller;

import com.stripe.Stripe;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.yumatic.backend.domain.exception.UserNotFoundException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.secondary.repository.JpaStripeWebhookEventRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/stripe")
@RequiredArgsConstructor
public class StripeController {

    private static final Logger log = LoggerFactory.getLogger(StripeController.class);

    @Value("${stripe.secret-key}")
    private String secretKey;

    @Value("${stripe.price-id-monthly}")
    private String monthlyPriceId;

    @Value("${stripe.price-id-yearly}")
    private String yearlyPriceId;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    @Value("${stripe.success-url}")
    private String successUrl;

    @Value("${stripe.cancel-url}")
    private String cancelUrl;

    @Value("${stripe.portal-return-url}")
    private String portalReturnUrl;

    private final UserService userService;
    private final JpaStripeWebhookEventRepository webhookEventRepository;

    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }

    @PostMapping("/create-checkout-session")
    public ResponseEntity<Map<String, String>> createCheckoutSession(
            @RequestBody Map<String, String> body
    ) throws StripeException {
        User currentUser = userService.getAuthenticatedUser();
        // Check if user is already subscribed.
        if (currentUser.isPro()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        String plan = body.get("plan"); // "monthly" or "yearly".
        // Validate plan.
        if (!"monthly".equals(plan) && !"yearly".equals(plan)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        String priceId = plan.equals("monthly") ? monthlyPriceId : yearlyPriceId;

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .setClientReferenceId(currentUser.getId().toString())
                .setCustomerEmail(currentUser.getEmail())
                .putMetadata("user_id", currentUser.getId().toString())
                .setSubscriptionData(SessionCreateParams.SubscriptionData.builder()
                        .putMetadata("user_id", currentUser.getId().toString())
                        .build())
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setPrice(priceId)
                                .setQuantity(1L)
                                .build()
                )
                .build();

        Session session = Session.create(params);

        return ResponseEntity.ok(Map.of("url", session.getUrl()));
    }

    @PostMapping("/create-portal-session")
    public ResponseEntity<Map<String, String>> createPortalSession() throws StripeException {
        User currentUser = userService.getAuthenticatedUser();
        // Only subscribed users should access the Costumer Portal.
        if (!currentUser.isPro()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        com.stripe.param.billingportal.SessionCreateParams params =
                com.stripe.param.billingportal.SessionCreateParams.builder()
                        .setCustomer(currentUser.getCustomerId())
                        .setReturnUrl(portalReturnUrl)
                        .build();

        com.stripe.model.billingportal.Session portalSession =
                com.stripe.model.billingportal.Session.create(params);

        return ResponseEntity.ok(Map.of("url", portalSession.getUrl()));
    }

    @PostMapping("/webhook")
    @Transactional
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().body("Invalid signature");
        }

        if (event.getId() != null && webhookEventRepository.markProcessed(event.getId()) == 0) {
            return ResponseEntity.ok("OK");
        }

        switch (event.getType()) {
            case "checkout.session.completed": // User subscribed correctly.
            case "checkout.session.async_payment_succeeded": // Delayed payment method settled.
                handleCheckoutCompleted(event);
                break;
            case "customer.subscription.updated":
                handleSubscriptionStatus(event, false);
                break;
            case "customer.subscription.deleted": // User cancelled or subscription lapsed.
                handleSubscriptionStatus(event, true);
                break;
        }

        return ResponseEntity.ok("OK");
    }

    private void handleCheckoutCompleted(Event event) {
        Optional<StripeObject> dataObject = deserialize(event);
        if (dataObject.isEmpty() || !(dataObject.get() instanceof Session session)) {
            log.warn("Ignoring Stripe event {} without a checkout session", event.getId());
            return;
        }

        // Delayed payment methods complete the session as "unpaid"; access is granted on async_payment_succeeded.
        if (!isPaidCheckout(session.getPaymentStatus())) {
            log.info("Waiting for payment of Stripe checkout event {} (status: {})", event.getId(), session.getPaymentStatus());
            return;
        }

        if (session.getClientReferenceId() == null || session.getCustomer() == null) {
            log.warn("Ignoring Stripe checkout event {} without user or customer identifiers", event.getId());
            return;
        }

        try {
            UUID userId = UUID.fromString(session.getClientReferenceId());
            userService.upgradeToPro(userId, session.getCustomer());
        } catch (IllegalArgumentException | UserNotFoundException exception) {
            log.warn("Ignoring Stripe checkout event {} for an unknown user", event.getId());
        }
    }

    private void handleSubscriptionStatus(Event event, boolean deleted) {
        Optional<StripeObject> dataObject = deserialize(event);
        if (dataObject.isEmpty() || !(dataObject.get() instanceof Subscription subscription)) {
            log.warn("Ignoring Stripe event {} without a subscription", event.getId());
            return;
        }

        if (subscription.getCustomer() == null) {
            log.warn("Ignoring Stripe subscription event {} without a customer identifier", event.getId());
            return;
        }

        boolean isPro = !deleted && isEntitledStatus(subscription.getStatus());
        userService.updateSubscriptionStatus(subscription.getCustomer(), isPro);
    }

    private boolean isEntitledStatus(String status) {
        return "active".equals(status) || "trialing".equals(status);
    }

    private boolean isPaidCheckout(String paymentStatus) {
        return "paid".equals(paymentStatus) || "no_payment_required".equals(paymentStatus);
    }

    /**
     * getObject() is empty when the event's API version differs from the SDK's pinned version.
     * Fall back to deserializeUnsafe() so a version mismatch doesn't silently drop paid upgrades.
     * If that also fails, throw so the transaction rolls back and Stripe retries the event.
     */
    private Optional<StripeObject> deserialize(Event event) {
        EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
        Optional<StripeObject> dataObject = deserializer.getObject();
        if (dataObject.isPresent()) {
            return dataObject;
        }

        log.warn("Stripe event {} has API version {}, which differs from the SDK's {}; deserializing unsafely",
                event.getId(), event.getApiVersion(), Stripe.API_VERSION);
        try {
            return Optional.ofNullable(deserializer.deserializeUnsafe());
        } catch (EventDataObjectDeserializationException e) {
            throw new IllegalStateException("Could not deserialize Stripe event " + event.getId(), e);
        }
    }

}
