# ADR-003: Introduce Dead-Letter Processing

## Status

Proposed

## Context

In a distributed, event-driven payment system, transaction failures are inevitable. Without a robust mechanism to handle these failures, there is a significant risk of transaction loss, reduced recoverability, and increased operational risk.

## Decision

We will introduce dead-letter processing for failed events. This means that events that cannot be successfully processed after a defined number of retries will be redirected to a Dead Letter Queue (DLQ) for investigation and potential replay.

## Consequences

*   **Positive:**
    *   **Prevent Transaction Loss:** Ensures that no transaction is silently dropped, providing a safety net for critical payment events.
    *   **Improved Recoverability:** Failed events can be manually or automatically reprocessed after issues are resolved, improving the overall system's ability to recover from errors.
    *   **Reduced Operational Risk:** Provides a clear mechanism for operators to identify, investigate, and resolve issues related to failed transactions.
    *   **Enhanced Observability:** The DLQ acts as a central point for monitoring and alerting on persistent processing failures.
*   **Negative:**
    *   **Increased Operational Overhead:** Requires processes and tools for monitoring the DLQ, investigating dead-lettered messages, and potentially replaying them.
    *   **Complexity in Event Handling:** Adds another layer of logic to event consumers to handle retries and dead-lettering.
    *   **Potential for Message Ordering Issues:** Replaying messages from a DLQ might disrupt the original event order if not handled carefully.
    *   **Storage Costs:** DLQs will consume storage, especially if failures are frequent or messages are large.