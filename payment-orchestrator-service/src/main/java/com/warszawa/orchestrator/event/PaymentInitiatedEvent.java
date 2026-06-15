package com.warszawa.orchestrator.event;

import java.math.BigDecimal;
import java.time.Instant;

public class PaymentInitiatedEvent {
    private String paymentId;
    private BigDecimal amount;
    private String currency;
    private String customerTier;
    private String merchantId;
    private String costDecision; // Decision from the gateway/orchestrator (e.g., ALLOW, DEGRADED)
    private String estimatedCost; // Estimated cost from the gateway
    private Instant timestamp;

    public PaymentInitiatedEvent() {
        this.timestamp = Instant.now();
    }

    public PaymentInitiatedEvent(String paymentId, BigDecimal amount, String currency,
                                 String customerTier, String merchantId,
                                 String costDecision, String estimatedCost) {
        this();
        this.paymentId = paymentId;
        this.amount = amount;
        this.currency = currency;
        this.customerTier = customerTier;
        this.merchantId = merchantId;
        this.costDecision = costDecision;
        this.estimatedCost = estimatedCost;
    }

    // Getters and Setters
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCustomerTier() {
        return customerTier;
    }

    public void setCustomerTier(String customerTier) {
        this.customerTier = customerTier;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getCostDecision() {
        return costDecision;
    }

    public void setCostDecision(String costDecision) {
        this.costDecision = costDecision;
    }

    public String getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(String estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "PaymentInitiatedEvent{" +
               "paymentId='" + paymentId + '\'' +
               ", amount=" + amount +
               ", currency='" + currency + '\'' +
               ", customerTier='" + customerTier + '\'' +
               ", merchantId='" + merchantId + '\'' +
               ", costDecision='" + costDecision + '\'' +
               ", estimatedCost='" + estimatedCost + '\'' +
               ", timestamp=" + timestamp +
               '}';
    }
}
