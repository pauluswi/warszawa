package com.warszawa.orchestrator.controller;

import com.warszawa.orchestrator.event.PaymentInitiatedEvent;
import com.warszawa.orchestrator.model.PaymentRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private static final String PAYMENT_INITIATED_TOPIC = "payment-initiated-events";

    private final KafkaOperations<String, PaymentInitiatedEvent> kafkaOperations;

    public PaymentController(KafkaOperations<String, PaymentInitiatedEvent> kafkaOperations) {
        this.kafkaOperations = kafkaOperations;
    }

    @PostMapping
    public Mono<ResponseEntity<String>> initiatePayment(
            @RequestBody PaymentRequest paymentRequest,
            @RequestHeader(HttpHeaders.FROM) String fromHeader, // This will be "cost-aware-api-gateway"
            @RequestHeader("X-Estimated-Cost") String estimatedCostHeader,
            @RequestHeader("X-Cost-Decision") String costDecisionHeader,
            @RequestHeader("X-Budget-Remaining") String budgetRemainingHeader,
            @RequestHeader(name = "X-Customer-Tier", required = false) String customerTierHeader // Optional, might be in PaymentRequest
    ) {
        log.info("Received payment request from gateway: {} | From: {} | Estimated Cost: {} | Cost Decision: {}",
                paymentRequest.getPaymentId(), fromHeader, estimatedCostHeader, costDecisionHeader);

        // Simulate Cost Policy Engine (CPE) logic within the orchestrator
        // In a real system, this would be a call to a dedicated CPE service.
        String orchestratorCostDecision = costDecisionHeader; // Start with gateway's decision
        String effectiveCustomerTier = Optional.ofNullable(customerTierHeader)
                                               .orElse(paymentRequest.getCustomerTier());

        if ("DEGRADED_PREMIUM_TIER_OVER_BUDGET".equals(costDecisionHeader)) {
            // Orchestrator might further decide to reject or route to a slower path
            log.warn("Orchestrator processing degraded request for Premium tier: {}", paymentRequest.getPaymentId());
            // For this showcase, we'll still allow it but log the degradation.
            // In a real scenario, this could mean publishing to a different Kafka topic (e.g., "payment-slow-path-events")
            // or returning a specific status.
        } else if ("FREE".equalsIgnoreCase(effectiveCustomerTier) && paymentRequest.getAmount().compareTo(new BigDecimal("1000")) > 0) {
            // Example: Orchestrator has its own policy - free tier cannot process large amounts
            orchestratorCostDecision = "REJECTED_ORCHESTRATOR_FREE_TIER_LARGE_AMOUNT";
            log.error("Orchestrator rejecting FREE tier payment {} due to large amount: {}", paymentRequest.getPaymentId(), paymentRequest.getAmount());
            return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Payment rejected by orchestrator: Free tier cannot process large amounts."));
        }


        // Create and publish the event to Kafka
        PaymentInitiatedEvent event = new PaymentInitiatedEvent(
                paymentRequest.getPaymentId(),
                paymentRequest.getAmount(),
                paymentRequest.getCurrency(),
                effectiveCustomerTier,
                paymentRequest.getMerchantId(),
                orchestratorCostDecision,
                estimatedCostHeader
        );

        return Mono.fromRunnable(() -> kafkaOperations.send(PAYMENT_INITIATED_TOPIC, event.getPaymentId(), event))
                .thenReturn(ResponseEntity.status(HttpStatus.ACCEPTED).body("Payment initiation request accepted. Payment ID: " + paymentRequest.getPaymentId()));
    }
}
