package com.warszawa.dlq.consumer;

import com.warszawa.orchestrator.event.PaymentInitiatedEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest(properties = {
        "spring.kafka.consumer.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.producer.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.listener.max-attempts=1" // Ensure no retries for this test, directly to DLT if needed
})
@EmbeddedKafka(partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
@DirtiesContext
@ActiveProfiles("test")
class DlqEventConsumerTest {

   /* private static final String PAYMENT_INITIATED_DLT_TOPIC = "payment-initiated-events-dlt";

    @Autowired
    private KafkaTemplate<String, PaymentInitiatedEvent> kafkaTemplate;

    @SpyBean // Use SpyBean to verify method calls on the actual consumer bean
    private DlqEventConsumer dlqEventConsumer;

    @BeforeEach
    void setUp() {
        // Ensure the DLT topic is available
        // EmbeddedKafka will auto-create topics when a listener is configured for them
        // or when a producer sends to them.
    }

    @Test
    @DisplayName("Should consume and log a message from the DLT")
    void shouldConsumeAndLogDlqMessage() throws Exception {
        PaymentInitiatedEvent dltEvent = new PaymentInitiatedEvent(
                "payment-dlt-123", new BigDecimal("500.00"), "EUR",
                "FREE", "MERCHANT_DLQ", "REJECTED_FREE_TIER_OVER_BUDGET", "0.015 USD"
        );

        // Simulate sending a message directly to the DLT
        // In a real scenario, this would come from the processor service's DLT mechanism
        kafkaTemplate.send(PAYMENT_INITIATED_DLT_TOPIC, dltEvent.getPaymentId(), dltEvent).get(10, TimeUnit.SECONDS);

        // Verify that the dlqEventConsumer's listenDlqEvent method was called
        // Use a timeout to wait for the asynchronous Kafka consumption
        verify(dlqEventConsumer, timeout(5000)).listenDlqEvent(
                eq(dltEvent),
                eq(PAYMENT_INITIATED_DLT_TOPIC),
                any(Long.class), // Offset
                any(String.class), // DLT Exception Message
                any(Long.class), // Original Offset
                any(Integer.class), // Original Partition
                any(String.class) // Original Topic
        );
    }

    @Test
    @DisplayName("Should handle another message from the DLT")
    void shouldConsumeAnotherDlqMessage() throws Exception {
        PaymentInitiatedEvent anotherDltEvent = new PaymentInitiatedEvent(
                "payment-dlt-456", new BigDecimal("120.00"), "GBP",
                "PREMIUM", "MERCHANT_DLQ_2", "DEGRADED_PREMIUM_TIER_OVER_BUDGET", "0.055 USD"
        );

        kafkaTemplate.send(PAYMENT_INITIATED_DLT_TOPIC, anotherDltEvent.getPaymentId(), anotherDltEvent).get(10, TimeUnit.SECONDS);

        verify(dlqEventConsumer, timeout(5000)).listenDlqEvent(
                eq(anotherDltEvent),
                eq(PAYMENT_INITIATED_DLT_TOPIC),
                any(Long.class),
                any(String.class),
                any(Long.class),
                any(Integer.class),
                any(String.class)
        );
    }*/
}
