# arc42 – Merchant Payment Platform

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/technologies/javase/21-ea-downloads.html)
[![Spring Boot 3.2.x](https://img.shields.io/badge/Spring_Boot-3.2.x-6DB33F.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud Gateway](https://img.shields.io/badge/Spring_Cloud_Gateway-2023.0.1-6DB33F.svg)](https://spring.io/projects/spring-cloud-gateway)
[![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-2.x-231F20.svg)](https://kafka.apache.org/)
[![Kubernetes](https://img.shields.io/badge/Deployment-Kubernetes-326CE5.svg)](https://kubernetes.io/)
[![AWS](https://img.shields.io/badge/Cloud-AWS-FF9900.svg)](https://aws.amazon.com/)

## High-Volume & Cost-Aware Merchant Payment Platform

---

# 1. Introduction and Goals

## Business Context

QR Payments is a conceptual architecture inspired by real-world experience building and modernizing QR payment ecosystems.

The platform processes merchant payments initiated through QR code scanning, enabling customers to complete transactions using participating financial institutions and e-wallet providers.

The architecture addresses the challenges of increasing transaction volumes, operational resilience, and the need for scalable integration across payment ecosystems, while also ensuring **economic sustainability and cost-efficient operations**.

---

## Business Goals

* Support growing merchant transaction volumes.
* Improve customer payment experience through fast transaction processing.
* Minimize service disruptions during peak periods.
* Enable rapid onboarding of new payment products and integrations.
* Increase operational visibility and fault recovery capabilities.
* **Ensure economic sustainability by optimizing cloud resource consumption.**

---

## Stakeholders

| Stakeholder          | Expectations                            |
| -------------------- | --------------------------------------- |
| Customers            | Fast and reliable payments              |
| Merchants            | Successful payment acceptance           |
| Product Owners       | Faster delivery of payment capabilities |
| Operations Team      | High observability and recoverability   |
| Partner Institutions | Stable integrations                     |
| Executive Management | Support business growth, **cost-efficient operations** |

---

## Quality Goals

| Priority | Quality Attribute | Target                        |
| -------- | ----------------- | ----------------------------- |
| 1        | Availability      | 99.95%                        |
| 2        | Performance       | 500+ TPS                      |
| 3        | Reliability      | No transaction loss           |
| 4        | Recoverability    | Replay failed transactions    |
| 5        | Scalability      | Horizontal growth             |
| 6        | Maintainability   | Independent service evolution |
| 7        | Cost Efficiency   | Optimize cost per transaction |

---

# 2. Architecture Constraints

* Existing payment ecosystem integrations must remain operational.
* Critical payment services require near-continuous availability.
* Architecture must support incremental modernization.
* Operational teams require transparent monitoring capabilities.
* Regulatory and audit requirements must be respected.
* **Cloud resource consumption must be actively managed to ensure economic sustainability.**

---

# 3. Context and Scope

## Business Context

```text
Customer
    ↓
Mobile Banking / E-Wallet
    ↓
Merchant QR Payment Platform
    ↓
Merchant Settlement
    ↓
Banking & Payment Ecosystem
```

---

## Technical Context

```text
Channels
    ↓
Cost-Aware API Gateway
    ↓
QR Transaction Orchestrator
    ↓
Kafka Event Backbone
    ↓
Payment Services
    ↓
Settlement Services
    ↓
Notification Services
    ↓
Cost Policy Engine (CPE)
    ↓
Cost Telemetry Pipeline

External:
- Partner Institutions
- Core Banking Systems
- Merchant Platforms
- AWS Cost Explorer / CUR
```

---

# 4. Solution Strategy

The architecture adopts the following approaches:

* Event-driven architecture to decouple services.
* Kafka as the transaction event backbone.
* Stateless services enabling independent scaling.
* Retry and dead-letter handling for fault recovery.
* Distributed observability using correlation identifiers.
* Containerized deployment to improve operational agility.
* **Cost-aware decision making, embedding financial intelligence into runtime behavior.**

---

# 5. Building Block View

## Level 1

### QR Payments

Responsibilities:

* Receive payment requests.
* Coordinate transaction processing.
* Integrate with external systems.
* Manage merchant settlement workflows.
* **Make cost-aware decisions for processing and routing.**

---

## Level 2

### Cost-Aware API Gateway

Responsibilities:

* Authentication.
* Routing.
* Rate limiting.
* **Adds cost metadata into headers.**
* **Performs pre-flight budget checks.**
* **Applies cost-based rate limiting.**

---

### QR Transaction Orchestrator

Responsibilities:

* Validate requests.
* Manage transaction lifecycle.
* Publish transaction events.
* **Consult Cost Policy Engine for processing decisions.**

---

### Kafka Platform

Responsibilities:

* Decouple services.
* Buffer traffic spikes.
* Enable asynchronous processing.

---

### Payment Processing Service

Responsibilities:

* Execute payment rules.
* Handle transaction authorization.
* Produce payment outcomes.
* **Consider cost implications for processing paths (e.g., premium vs. standard clearing).**

---

### Merchant Settlement Service

Responsibilities:

* Calculate settlement amounts.
* Prepare merchant postings.
* Support reconciliation activities.

---

### Notification Service

Responsibilities:

* Notify channels regarding transaction outcomes.
* Deliver asynchronous updates.

---

### Monitoring Platform

Responsibilities:

* Centralized logging.
* Metrics collection.
* Distributed tracing.
* Operational alerting.
* **Integrates with Cost Telemetry Pipeline for financial observability.**

---

### Cost Policy Engine (CPE)

Responsibilities:

* **Evaluates real-time cost policies based on request context and estimated costs.**
* **Provides decisions for routing, throttling, degradation, or rejection.**
* **Answers questions like: "Should this request be processed?", "Should it go to Service A or Service B?", "Is this customer worth real-time processing?".**

---

### Cost Telemetry Pipeline

Responsibilities:

* **Captures and aggregates financial telemetry (cost per endpoint, customer, transaction, feature).**
* **Feeds cost data to monitoring platforms and historical analysis (e.g., S3).**

---

# 6. Runtime View

## Successful QR Payment

```text
1. Customer scans merchant QR code.

2. Channel submits payment request.

3. Cost-Aware API Gateway authenticates request, adds cost metadata, and performs pre-flight budget check.

4. QR Transaction Orchestrator validates transaction and consults Cost Policy Engine for processing decision.

5. Transaction event published to Kafka.

6. Payment Service consumes event, potentially making cost-aware routing decisions.

7. Settlement Service prepares merchant settlement information.

8. Notification Service distributes transaction status.

9. Customer receives payment confirmation.

10. Cost Telemetry Pipeline captures cost data for the transaction.
```

---

## Failure Scenario

```text
Consumer Failure
        ↓
Retry Policy (potentially cost-aware)
        ↓
Dead Letter Queue
        ↓
Operational Investigation
        ↓
Replay Processing
```

---

# 7. Deployment View

```text
+----------------------------------------------------+
| Kubernetes Cluster                                 |
|                                                    |
| Cost-Aware API Gateway Pods                        |
| QR Orchestrator Pods                               |
| Payment Service Pods                               |
| Settlement Service Pods                            |
| Notification Service Pods                          |
| Cost Policy Engine Pods                            |
|                                                    |
| Kafka Cluster                                      |
|                                                    |
| Monitoring Stack                                   |
| Cost Telemetry Pipeline                            |
|                                                    |
+----------------------------------------------------+
```

Characteristics:

* Stateless workloads.
* Independent service deployment.
* Horizontal scaling.
* Resilient messaging infrastructure.
* **Cost-aware autoscaling (e.g., scale when revenue per request > cost per request).**

---

# 8. Cross-Cutting Concepts

## Reliability

* Retry mechanisms.
* Dead-letter queues.
* Replay processing.
* Correlation identifiers.

---

## Scalability

* Kafka partitioning.
* Independent service scaling.
* Load-balanced ingress.
* **Cost-aware autoscaling.**

---

## Security

* TLS-secured communication.
* Authentication and authorization.
* Audit logging.

---

## Observability

* Centralized logs.
* Distributed tracing.
* SLA dashboards.
* Proactive alerting.
* **Financial telemetry (cost per endpoint, customer, transaction).**

---

## Cost-Awareness

* **Cost as a first-class runtime signal.**
* **Budget-aware decisions (degrade, switch paths, reject low-value traffic).**
* **Cost Policy Engine for real-time decision making.**
* **Cost Telemetry Pipeline for financial observability.**
* **Cost-aware API Gateway for pre-flight checks and metadata injection.**

---

# 9. Architectural Decisions

## ADR-001 – Adopt Event-Driven Architecture

### Decision

Use Kafka-based asynchronous communication between payment components.

### Rationale

* Improve scalability.
* Reduce coupling.
* Increase fault isolation.

---

## ADR-002 – Design Stateless Services

### Decision

Implement payment services as stateless components.

### Rationale

* Simplify scaling.
* Improve resiliency.
* Accelerate deployments.

---

## ADR-003 – Introduce Dead-Letter Processing

### Decision

Failed events are redirected for investigation and replay.

### Rationale

* Prevent transaction loss.
* Improve recoverability.
* Reduce operational risk.

---

## ADR-004 – Adopt Cost-Aware Architecture

### Decision

Embed financial intelligence directly into runtime behavior, treating cost as a first-class signal for decision-making.

### Rationale

* Ensure economic sustainability in cloud-native environments.
* Optimize resource utilization based on business value.
* Proactively manage and control cloud spend.

---

# 10. Quality Requirements

## Performance

Support sustained transaction throughput exceeding 500 TPS.

---

## Availability

Provide 99.95% service availability.

---

## Reliability

Avoid silent transaction failures.

---

## Scalability

Accommodate increasing merchant adoption through horizontal expansion.

---

## Cost Efficiency

**Maintain an optimized cost-per-transaction, ensuring profitability and sustainable operations.**

---

# 11. Risks and Technical Debt

## Risks

* Operational complexity of distributed systems.
* Event schema evolution challenges.
* Dependency on messaging infrastructure.
* **Complexity in accurately estimating and tracking costs at runtime.**
* **Overhead of managing and evolving cost policies.**
* **Potential for performance impact due to real-time cost evaluations.**

---

## Mitigations

* Event governance standards.
* Automated monitoring.
* Clear service ownership boundaries.
* **Standardized cost telemetry and robust Cost Policy Engine.**
* **Automated testing and validation of cost policies.**
* **Careful design and optimization of cost-aware components to minimize latency.**

---

# 12. Glossary

| Term           | Meaning                                   |
| -------------- | ----------------------------------------- |
| TPS            | Transactions Per Second                   |
| EDA            | Event-Driven Architecture                 |
| DLQ            | Dead Letter Queue                         |
| SLA            | Service Level Agreement                   |
| Correlation ID | End-to-end transaction identifier         |
| Settlement     | Merchant payment finalization             |
| QR Payment     | QR-based merchant transaction             |
| **Cost-Aware Architecture** | **Architectural principle where cost is a first-class runtime signal.** |
| **Cost Policy Engine (CPE)** | **Component that evaluates cost policies to make runtime decisions.** |
| **FinOps**     | **Operational framework for cloud financial management.** |
