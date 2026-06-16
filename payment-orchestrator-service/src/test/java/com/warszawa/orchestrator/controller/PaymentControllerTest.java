package com.warszawa.orchestrator.controller;

import com.warszawa.orchestrator.event.PaymentInitiatedEvent;
import com.warszawa.orchestrator.model.PaymentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private KafkaOperations<String, PaymentInitiatedEvent> kafkaOperations;

    @InjectMocks
    private PaymentController paymentController;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToController(paymentController).build();
    }

    @Test
    @DisplayName("Should accept payment and publish event to Kafka for ALLOWED request")
    void shouldAcceptAndPublishAllowedPayment() {
        PaymentRequest request = new PaymentRequest(new BigDecimal("100.00"), "USD", "PREMIUM", "MERCHANT_001");

        // Mock KafkaOperations.send here as it's expected to be called
        when(kafkaOperations.send(any(String.class), any(String.class), any(PaymentInitiatedEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        webTestClient.post().uri("/payments")
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .header(HttpHeaders.FROM, "cost-aware-api-gateway")
                .header("X-Estimated-Cost", "0.005 USD")
                .header("X-Cost-Decision", "ALLOW")
                .header("X-Budget-Remaining", "99.995 USD")
                .header("X-Customer-Tier", "PREMIUM")
                .bodyValue(request)
                .exchange()
                .expectStatus().isAccepted()
                .expectBody(String.class).isEqualTo("Payment initiation request accepted. Payment ID: " + request.getPaymentId());

        ArgumentCaptor<PaymentInitiatedEvent> eventCaptor = ArgumentCaptor.forClass(PaymentInitiatedEvent.class);
        verify(kafkaOperations).send(eq("payment-initiated-events"), eq(request.getPaymentId()), eventCaptor.capture());

        PaymentInitiatedEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.getPaymentId()).isEqualTo(request.getPaymentId());
        assertThat(capturedEvent.getAmount()).isEqualTo(request.getAmount());
        assertThat(capturedEvent.getCustomerTier()).isEqualTo("PREMIUM");
        assertThat(capturedEvent.getCostDecision()).isEqualTo("ALLOW");
        assertThat(capturedEvent.getEstimatedCost()).isEqualTo("0.005 USD");
    }

    @Test
    @DisplayName("Should accept payment and publish event for DEGRADED request")
    void shouldAcceptAndPublishDegradedPayment() {
        PaymentRequest request = new PaymentRequest(new BigDecimal("1000.00"), "USD", "PREMIUM", "MERCHANT_002");

        // Mock KafkaOperations.send here as it's expected to be called
        when(kafkaOperations.send(any(String.class), any(String.class), any(PaymentInitiatedEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        webTestClient.post().uri("/payments")
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .header(HttpHeaders.FROM, "cost-aware-api-gateway")
                .header("X-Estimated-Cost", "0.06 USD")
                .header("X-Cost-Decision", "DEGRADED_PREMIUM_TIER_OVER_BUDGET")
                .header("X-Budget-Remaining", "99.94 USD")
                .header("X-Customer-Tier", "PREMIUM")
                .bodyValue(request)
                .exchange()
                .expectStatus().isAccepted()
                .expectBody(String.class).isEqualTo("Payment initiation request accepted. Payment ID: " + request.getPaymentId());

        ArgumentCaptor<PaymentInitiatedEvent> eventCaptor = ArgumentCaptor.forClass(PaymentInitiatedEvent.class);
        verify(kafkaOperations).send(eq("payment-initiated-events"), eq(request.getPaymentId()), eventCaptor.capture());

        PaymentInitiatedEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.getPaymentId()).isEqualTo(request.getPaymentId());
        assertThat(capturedEvent.getAmount()).isEqualTo(request.getAmount());
        assertThat(capturedEvent.getCustomerTier()).isEqualTo("PREMIUM");
        assertThat(capturedEvent.getCostDecision()).isEqualTo("DEGRADED_PREMIUM_TIER_OVER_BUDGET");
        assertThat(capturedEvent.getEstimatedCost()).isEqualTo("0.06 USD");
    }

    @Test
    @DisplayName("Should reject FREE tier payment with large amount by orchestrator policy")
    void shouldRejectFreeTierLargeAmount() {
        PaymentRequest request = new PaymentRequest(new BigDecimal("1500.00"), "USD", "FREE", "MERCHANT_003");

        webTestClient.post().uri("/payments")
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .header(HttpHeaders.FROM, "cost-aware-api-gateway")
                .header("X-Estimated-Cost", "0.008 USD") // Gateway allowed it
                .header("X-Cost-Decision", "ALLOW")
                .header("X-Budget-Remaining", "99.992 USD")
                .header("X-Customer-Tier", "FREE")
                .bodyValue(request)
                .exchange()
                .expectStatus().isForbidden() // Orchestrator rejects
                .expectBody(String.class).isEqualTo("Payment rejected by orchestrator: Free tier cannot process large amounts.");

        // Verify that KafkaOperations.send was NOT called
        verify(kafkaOperations, org.mockito.Mockito.never()).send(any(), any(), any());
    }

    @Test
    @DisplayName("Should use customer tier from request body if header is missing")
    void shouldUseCustomerTierFromRequestBody() {
        PaymentRequest request = new PaymentRequest(new BigDecimal("50.00"), "USD", "FREE", "MERCHANT_004");

        // Mock KafkaOperations.send here as it's expected to be called
        when(kafkaOperations.send(any(String.class), any(String.class), any(PaymentInitiatedEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        webTestClient.post().uri("/payments")
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .header(HttpHeaders.FROM, "cost-aware-api-gateway")
                .header("X-Estimated-Cost", "0.005 USD")
                .header("X-Cost-Decision", "ALLOW")
                .header("X-Budget-Remaining", "99.995 USD")
                // No X-Customer-Tier header
                .bodyValue(request)
                .exchange()
                .expectStatus().isAccepted();

        ArgumentCaptor<PaymentInitiatedEvent> eventCaptor = ArgumentCaptor.forClass(PaymentInitiatedEvent.class);
        verify(kafkaOperations).send(eq("payment-initiated-events"), eq(request.getPaymentId()), eventCaptor.capture());

        PaymentInitiatedEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.getCustomerTier()).isEqualTo("FREE"); // Should pick from request body
    }
}
