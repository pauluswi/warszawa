package com.warszawa.gateway.service;

import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.math.BigDecimal;

@Component
public class DefaultCostEstimator implements CostEstimator {

    @Override
    public BigDecimal estimateCost(ServerWebExchange exchange, String customerTier) {
        // This is a highly simplified mock.
        // In a real system, this would involve complex logic, potentially calling a dedicated service.
        String path = exchange.getRequest().getPath().value();
        BigDecimal baseCost = new BigDecimal("0.001"); // Base cost per request

        if (path.contains("/payments")) {
            baseCost = baseCost.add(new BigDecimal("0.002")); // Payments are more expensive
        }

        if ("PREMIUM".equalsIgnoreCase(customerTier)) {
            baseCost = baseCost.add(new BigDecimal("0.001")); // Premium might have slightly higher base cost for better service
        } else {
            baseCost = baseCost.add(new BigDecimal("0.005")); // Free tier might be routed to more expensive paths if not managed
        }

        // Simulate some variability
        return baseCost.multiply(new BigDecimal(Math.random() * 2 + 0.5)); // Random factor between 0.5 and 2.5
    }
}
