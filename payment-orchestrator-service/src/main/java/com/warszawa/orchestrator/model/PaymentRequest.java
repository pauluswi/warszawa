package com.warszawa.orchestrator.model;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentRequest {
    private String paymentId;
    private BigDecimal amount;
    private String currency;
    private String customerTier; // e.g., FREE, PREMIUM
    private String merchantId;

    public PaymentRequest() {
        this.paymentId = UUID.randomUUID().toString();
    }

    public PaymentRequest(BigDecimal amount, String currency, String customerTier, String merchantId) {
        this();
        this.amount = amount;
        this.currency = currency;
        this.customerTier = customerTier;
        this.merchantId = merchantId;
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


    @Override
    public String toString() {
        return "PaymentRequest{" +
               "paymentId='" + paymentId + '\'' +
               ", amount=" + amount +
               ", currency='" + currency + '\'' +
               ", customerTier='" + customerTier + '\'' +
               ", merchantId='" + merchantId + '\'' +
               '}';
    }
}
