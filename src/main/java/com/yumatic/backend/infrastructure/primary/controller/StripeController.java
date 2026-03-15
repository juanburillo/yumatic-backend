package com.yumatic.backend.infrastructure.primary.controller;

import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/stripe")
@RequiredArgsConstructor
public class StripeController {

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

    private final UserService userService;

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

    @PostMapping("/webhook")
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

        if ("checkout.session.completed".equals(event.getType())) {
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElseThrow();
            UUID userId = UUID.fromString(session.getClientReferenceId());
            String customerId = session.getCustomer();
            userService.upgradeToPro(userId, customerId);
        }

        return ResponseEntity.ok("OK");
    }

}
