package com.yumatic.backend.infrastructure.primary.controller;

import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.secondary.repository.JpaStripeWebhookEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StripeController")
class StripeControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private JpaStripeWebhookEventRepository webhookEventRepository;

    @InjectMocks
    private StripeController underTest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(underTest, "secretKey", "sk_test_fake");
        ReflectionTestUtils.setField(underTest, "monthlyPriceId", "price_monthly_test");
        ReflectionTestUtils.setField(underTest, "yearlyPriceId", "price_yearly_test");
        ReflectionTestUtils.setField(underTest, "webhookSecret", "whsec_fake");
        lenient().when(webhookEventRepository.markProcessed(anyString())).thenReturn(1);
    }

    @Nested
    @DisplayName("createCheckoutSession()")
    class CreateCheckoutSessionTests {

        @Test
        @DisplayName("Should create session with monthly price ID when plan is monthly")
        void shouldCreateSessionWithMonthlyPriceIdWhenPlanIsMonthly() throws Exception {
            UUID userId = UUID.randomUUID();
            User user = new User(userId, "user@example.com", "Test User", "password", (byte) 3, null, false, null, null, null);
            Session mockSession = mock(Session.class);

            when(userService.getAuthenticatedUser()).thenReturn(user);
            when(mockSession.getUrl()).thenReturn("https://checkout.stripe.com/session/monthly");

            try (MockedStatic<Session> sessionStatic = mockStatic(Session.class)) {
                sessionStatic.when(() -> Session.create(any(SessionCreateParams.class))).thenReturn(mockSession);

                ResponseEntity<Map<String, String>> result = underTest.createCheckoutSession(Map.of("plan", "monthly"));

                ArgumentCaptor<SessionCreateParams> captor = ArgumentCaptor.forClass(SessionCreateParams.class);
                sessionStatic.verify(() -> Session.create(captor.capture()));

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                assertThat(result.getBody()).containsEntry("url", "https://checkout.stripe.com/session/monthly");
                assertThat(captor.getValue().getLineItems().get(0).getPrice()).isEqualTo("price_monthly_test");
                assertThat(captor.getValue().getClientReferenceId()).isEqualTo(userId.toString());
                assertThat(captor.getValue().getCustomerEmail()).isEqualTo("user@example.com");
                assertThat(captor.getValue().getMetadata()).containsEntry("user_id", userId.toString());
                assertThat(captor.getValue().getSubscriptionData().getMetadata())
                        .containsEntry("user_id", userId.toString());
            }
        }

        @Test
        @DisplayName("Should create session with yearly price ID when plan is yearly")
        void shouldCreateSessionWithYearlyPriceIdWhenPlanIsYearly() throws Exception {
            UUID userId = UUID.randomUUID();
            User user = new User(userId, "user@example.com", "Test User", "password", (byte) 3, null, false, null, null, null);
            Session mockSession = mock(Session.class);

            when(userService.getAuthenticatedUser()).thenReturn(user);
            when(mockSession.getUrl()).thenReturn("https://checkout.stripe.com/session/yearly");

            try (MockedStatic<Session> sessionStatic = mockStatic(Session.class)) {
                sessionStatic.when(() -> Session.create(any(SessionCreateParams.class))).thenReturn(mockSession);

                ResponseEntity<Map<String, String>> result = underTest.createCheckoutSession(Map.of("plan", "yearly"));

                ArgumentCaptor<SessionCreateParams> captor = ArgumentCaptor.forClass(SessionCreateParams.class);
                sessionStatic.verify(() -> Session.create(captor.capture()));

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                assertThat(result.getBody()).containsEntry("url", "https://checkout.stripe.com/session/yearly");
                assertThat(captor.getValue().getLineItems().get(0).getPrice()).isEqualTo("price_yearly_test");
            }
        }
    }

    @Nested
    @DisplayName("handleWebhook()")
    class HandleWebhookTests {

        @Test
        @DisplayName("Should return 400 when signature is invalid")
        void shouldReturn400WhenSignatureIsInvalid() {
            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any()))
                        .thenThrow(new SignatureVerificationException("Invalid signature", "bad-sig"));

                ResponseEntity<String> result = underTest.handleWebhook("payload", "bad-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(400);
                assertThat(result.getBody()).isEqualTo("Invalid signature");
                verify(userService, never()).upgradeToPro(any(), any());
            }
        }

        @Test
        @DisplayName("Should call upgradeToPro when checkout.session.completed event is received")
        void shouldCallUpgradeToProWhenCheckoutSessionCompletedEventIsReceived() {
            UUID userId = UUID.randomUUID();
            String customerId = "cus_test_123";

            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Session mockSession = mock(Session.class);

            when(mockEvent.getType()).thenReturn("checkout.session.completed");
            when(mockEvent.getId()).thenReturn("evt_checkout_123");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSession));
            when(mockSession.getPaymentStatus()).thenReturn("paid");
            when(mockSession.getClientReferenceId()).thenReturn(userId.toString());
            when(mockSession.getCustomer()).thenReturn(customerId);

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                assertThat(result.getBody()).isEqualTo("OK");
                verify(userService).upgradeToPro(userId, customerId);
                verify(webhookEventRepository).markProcessed("evt_checkout_123");
            }
        }

        @Test
        @DisplayName("Should not upgrade when checkout completes with an unpaid delayed payment")
        void shouldNotUpgradeWhenCheckoutCompletesUnpaid() {
            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Session mockSession = mock(Session.class);

            when(mockEvent.getType()).thenReturn("checkout.session.completed");
            when(mockEvent.getId()).thenReturn("evt_checkout_unpaid");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSession));
            when(mockSession.getPaymentStatus()).thenReturn("unpaid");

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                verify(userService, never()).upgradeToPro(any(), any());
            }
        }

        @Test
        @DisplayName("Should upgrade when a delayed checkout payment succeeds")
        void shouldUpgradeWhenAsyncPaymentSucceeds() {
            UUID userId = UUID.randomUUID();
            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Session mockSession = mock(Session.class);

            when(mockEvent.getType()).thenReturn("checkout.session.async_payment_succeeded");
            when(mockEvent.getId()).thenReturn("evt_async_paid");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSession));
            when(mockSession.getPaymentStatus()).thenReturn("paid");
            when(mockSession.getClientReferenceId()).thenReturn(userId.toString());
            when(mockSession.getCustomer()).thenReturn("cus_async_123");

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                verify(userService).upgradeToPro(userId, "cus_async_123");
            }
        }

        @Test
        @DisplayName("Should fall back to unsafe deserialization on an API version mismatch")
        void shouldFallBackToUnsafeDeserializationOnApiVersionMismatch() throws Exception {
            UUID userId = UUID.randomUUID();
            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Session mockSession = mock(Session.class);

            when(mockEvent.getType()).thenReturn("checkout.session.completed");
            when(mockEvent.getId()).thenReturn("evt_version_mismatch");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.empty());
            when(mockDeserializer.deserializeUnsafe()).thenReturn(mockSession);
            when(mockSession.getPaymentStatus()).thenReturn("paid");
            when(mockSession.getClientReferenceId()).thenReturn(userId.toString());
            when(mockSession.getCustomer()).thenReturn("cus_mismatch_123");

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                verify(userService).upgradeToPro(userId, "cus_mismatch_123");
            }
        }

        @Test
        @DisplayName("Should fail so Stripe retries when the event cannot be deserialized")
        void shouldFailWhenEventCannotBeDeserialized() throws Exception {
            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);

            when(mockEvent.getType()).thenReturn("checkout.session.completed");
            when(mockEvent.getId()).thenReturn("evt_undeserializable");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.empty());
            when(mockDeserializer.deserializeUnsafe())
                    .thenThrow(new EventDataObjectDeserializationException("bad json", "{}"));

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                assertThatThrownBy(() -> underTest.handleWebhook("payload", "valid-sig"))
                        .isInstanceOf(IllegalStateException.class);
                verify(userService, never()).upgradeToPro(any(), any());
            }
        }

        @Test
        @DisplayName("Should remove Pro access when customer.subscription.deleted event is received")
        void shouldRemoveProAccessWhenSubscriptionDeletedEventIsReceived() {
            String customerId = "cus_test_123";

            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Subscription mockSubscription = mock(Subscription.class);

            when(mockEvent.getType()).thenReturn("customer.subscription.deleted");
            when(mockEvent.getId()).thenReturn("evt_deleted_123");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSubscription));
            when(mockSubscription.getCustomer()).thenReturn(customerId);

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                assertThat(result.getBody()).isEqualTo("OK");
                verify(userService).updateSubscriptionStatus(customerId, false);
            }
        }

        @Test
        @DisplayName("Should derive Pro access from subscription updates")
        void shouldDeriveProAccessFromSubscriptionUpdates() {
            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Subscription mockSubscription = mock(Subscription.class);

            when(mockEvent.getId()).thenReturn("evt_updated_123");
            when(mockEvent.getType()).thenReturn("customer.subscription.updated");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSubscription));
            when(mockSubscription.getCustomer()).thenReturn("cus_test_123");
            when(mockSubscription.getStatus()).thenReturn("active");

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                verify(userService).updateSubscriptionStatus("cus_test_123", true);
            }
        }

        @Test
        @DisplayName("Should remove Pro access for a non-entitled subscription status")
        void shouldRemoveProAccessForNonEntitledSubscriptionStatus() {
            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Subscription mockSubscription = mock(Subscription.class);

            when(mockEvent.getId()).thenReturn("evt_past_due_123");
            when(mockEvent.getType()).thenReturn("customer.subscription.updated");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSubscription));
            when(mockSubscription.getCustomer()).thenReturn("cus_test_123");
            when(mockSubscription.getStatus()).thenReturn("past_due");

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                verify(userService).updateSubscriptionStatus("cus_test_123", false);
            }
        }

        @Test
        @DisplayName("Should ignore a repeated event after it has been processed")
        void shouldIgnoreRepeatedEvent() {
            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Subscription mockSubscription = mock(Subscription.class);
            when(mockEvent.getId()).thenReturn("evt_repeated_123");
            when(mockEvent.getType()).thenReturn("customer.subscription.updated");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSubscription));
            when(mockSubscription.getCustomer()).thenReturn("cus_test_123");
            when(mockSubscription.getStatus()).thenReturn("active");
            when(webhookEventRepository.markProcessed("evt_repeated_123")).thenReturn(1, 0);

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> firstResult = underTest.handleWebhook("payload", "valid-sig");
                ResponseEntity<String> repeatedResult = underTest.handleWebhook("payload", "valid-sig");

                assertThat(firstResult.getStatusCode().value()).isEqualTo(200);
                assertThat(repeatedResult.getStatusCode().value()).isEqualTo(200);
                verify(userService, times(1)).updateSubscriptionStatus("cus_test_123", true);
                verify(webhookEventRepository, times(2)).markProcessed("evt_repeated_123");
            }
        }

        @Test
        @DisplayName("Should accept an event for an unknown Stripe customer")
        void shouldAcceptEventForUnknownCustomer() {
            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Subscription mockSubscription = mock(Subscription.class);

            when(mockEvent.getId()).thenReturn("evt_unknown_customer");
            when(mockEvent.getType()).thenReturn("customer.subscription.deleted");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSubscription));
            when(mockSubscription.getCustomer()).thenReturn("cus_unknown");

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                verify(userService).updateSubscriptionStatus("cus_unknown", false);
                verify(webhookEventRepository).markProcessed("evt_unknown_customer");
            }
        }

        @Test
        @DisplayName("Should not handle unrecognized event types")
        void shouldNotHandleUnrecognizedEventTypes() {
            Event mockEvent = mock(Event.class);
            when(mockEvent.getId()).thenReturn("evt_ignored_123");
            when(mockEvent.getType()).thenReturn("payment_intent.succeeded");

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                assertThat(result.getBody()).isEqualTo("OK");
                verify(userService, never()).upgradeToPro(any(), any());
                verify(userService, never()).updateSubscriptionStatus(any(), anyBoolean());
            }
        }
    }

}
