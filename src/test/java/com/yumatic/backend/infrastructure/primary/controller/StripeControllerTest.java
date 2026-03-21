package com.yumatic.backend.infrastructure.primary.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StripeController")
class StripeControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private StripeController underTest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(underTest, "secretKey", "sk_test_fake");
        ReflectionTestUtils.setField(underTest, "monthlyPriceId", "price_monthly_test");
        ReflectionTestUtils.setField(underTest, "yearlyPriceId", "price_yearly_test");
        ReflectionTestUtils.setField(underTest, "webhookSecret", "whsec_fake");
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
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSession));
            when(mockSession.getClientReferenceId()).thenReturn(userId.toString());
            when(mockSession.getCustomer()).thenReturn(customerId);

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                assertThat(result.getBody()).isEqualTo("OK");
                verify(userService).upgradeToPro(userId, customerId);
            }
        }

        @Test
        @DisplayName("Should call downgradeFromPro when customer.subscription.deleted event is received")
        void shouldCallDowngradeFromProWhenSubscriptionDeletedEventIsReceived() {
            String customerId = "cus_test_123";

            Event mockEvent = mock(Event.class);
            EventDataObjectDeserializer mockDeserializer = mock(EventDataObjectDeserializer.class);
            Subscription mockSubscription = mock(Subscription.class);

            when(mockEvent.getType()).thenReturn("customer.subscription.deleted");
            when(mockEvent.getDataObjectDeserializer()).thenReturn(mockDeserializer);
            when(mockDeserializer.getObject()).thenReturn(Optional.of(mockSubscription));
            when(mockSubscription.getCustomer()).thenReturn(customerId);

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                assertThat(result.getBody()).isEqualTo("OK");
                verify(userService).downgradeFromPro(customerId);
            }
        }

        @Test
        @DisplayName("Should not handle unrecognized event types")
        void shouldNotHandleUnrecognizedEventTypes() {
            Event mockEvent = mock(Event.class);
            when(mockEvent.getType()).thenReturn("payment_intent.succeeded");

            try (MockedStatic<Webhook> webhookStatic = mockStatic(Webhook.class)) {
                webhookStatic.when(() -> Webhook.constructEvent(any(), any(), any())).thenReturn(mockEvent);

                ResponseEntity<String> result = underTest.handleWebhook("payload", "valid-sig");

                assertThat(result.getStatusCode().value()).isEqualTo(200);
                assertThat(result.getBody()).isEqualTo("OK");
                verify(userService, never()).upgradeToPro(any(), any());
                verify(userService, never()).downgradeFromPro(any());
            }
        }
    }

}
