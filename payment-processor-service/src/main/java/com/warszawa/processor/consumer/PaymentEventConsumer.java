package com.warszawa.processor.consumer;

import com.warszawa.orchestrator.event.PaymentInitiatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
    private final Random random = new Random();

    // This annotation configures a retry topic and a dead-letter topic automatically.
    // The 'attempts' property in application.yml (spring.kafka.listener.max-attempts)
    // will determine the number of retries before sending to the DLQ.
    @RetryableTopic(
            attempts = "${spring.kafka.listener.max-attempts}", // Uses value from application.yml
            backoff = @Backoff(delay = 1000, multiplier = 2), // 1s, 2s, 4s delay between retries
            autoCreateTopics = "true", // Automatically create retry and DLT topics
            dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR, // Always retry on error before DLT
            dltTopicSuffix = "-dlt" // Suffix for the Dead Letter Topic
    )
    @KafkaListener(topics = "payment-initiated-events", groupId = "${spring.kafka.consumer.group-id}")
    public void listenPaymentInitiatedEvent(
            @Payload PaymentInitiatedEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(KafkaHeaders.DELIVERY_ATTEMPT) int deliveryAttempt // Spring Kafka 2.8+
    ) {
        log.info("Received PaymentInitiatedEvent [PaymentId: {}, CustomerTier: {}, CostDecision: {}, EstimatedCost: {}] from topic {} at offset {} (Attempt: {})",
                event.getPaymentId(), event.getCustomerTier(), event.getCostDecision(), event.getEstimatedCost(), topic, offset, deliveryAttempt);

        // Simulate payment processing logic
        // Introduce random failures to demonstrate retry and DLQ
        if (random.nextInt(100) < 40) { // 40% chance of failure
            log.error("Simulating processing failure for PaymentId: {}. This will trigger a retry.", event.getPaymentId());
            throw new RuntimeException("Simulated payment processing failure");
        }

        // Simulate a specific failure for "DEGRADED" payments to show a different path
        if ("DEGRADED_PREMIUM_TIER_OVER_BUDGET".equals(event.getCostDecision())) {
            log.warn("Processing DEGRADED payment for PaymentId: {}. This might take longer or use a cheaper path.", event.getPaymentId());
            // In a real scenario, this could involve calling a different, cheaper external service
            // or introducing an artificial delay.
            try {
                Thread.sleep(2000); // Simulate longer processing for degraded path
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        log.info("Successfully processed PaymentId: {}", event.getPaymentId());
        // In a real system, this would involve updating payment status in a database,
        // sending a "PaymentProcessedEvent" to another Kafka topic, etc.
    }
}
