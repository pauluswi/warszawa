package com.warszawa.dlq.consumer;

import com.warszawa.orchestrator.event.PaymentInitiatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class DlqEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(DlqEventConsumer.class);

    // This listener specifically targets the Dead Letter Topic (DLT)
    // The DLT name is derived from the original topic + "-dlt" suffix as configured in PaymentEventConsumer
    @KafkaListener(topics = "payment-initiated-events-dlt", groupId = "${spring.kafka.consumer.group-id}")
    public void listenDlqEvent(
            @Payload PaymentInitiatedEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(KafkaHeaders.DLT_EXCEPTION_MESSAGE) String dltExceptionMessage,
            @Header(KafkaHeaders.DLT_ORIGINAL_OFFSET) Long originalOffset,
            @Header(KafkaHeaders.DLT_ORIGINAL_PARTITION) Integer originalPartition,
            @Header(KafkaHeaders.DLT_ORIGINAL_TOPIC) String originalTopic
    ) {
        log.error("--- DLQ Event Received ---");
        log.error("PaymentId: {}", event.getPaymentId());
        log.error("Original Topic: {}, Original Partition: {}, Original Offset: {}", originalTopic, originalPartition, originalOffset);
        log.error("DLQ Topic: {}, DLQ Offset: {}", topic, offset);
        log.error("Customer Tier: {}, Cost Decision: {}, Estimated Cost: {}", event.getCustomerTier(), event.getCostDecision(), event.getEstimatedCost());
        log.error("Exception Message: {}", dltExceptionMessage);
        log.error("--- Operational Investigation Required ---");
        // In a real system, this would trigger alerts, create a ticket in an incident management system,
        // or store the event in a database for manual review and replay.
    }
}
