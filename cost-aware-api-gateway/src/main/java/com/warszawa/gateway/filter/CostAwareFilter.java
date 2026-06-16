package com.warszawa.gateway.filter;

import com.warszawa.gateway.service.CostEstimator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Optional;

public class CostAwareFilter implements GatewayFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CostAwareFilter.class);

    // For demonstration, we'll use static thresholds and mock values.
    // In a real system, these would come from a configuration service or a dedicated Cost Policy Engine.
    private static final BigDecimal FREE_TIER_MAX_COST = new BigDecimal("0.01"); // Max cost for a free tier transaction
    private static final BigDecimal PREMIUM_TIER_MAX_COST = new BigDecimal("0.05"); // Max cost for a premium tier transaction
    private static final BigDecimal MOCK_DAILY_BUDGET = new BigDecimal("100.00"); // Mock daily budget for the gateway

    private final CostEstimator costEstimator; // Inject the CostEstimator

    public CostAwareFilter(CostEstimator costEstimator) {
        this.costEstimator = costEstimator;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1. Extract relevant request attributes (e.g., customer tier, amount)
        // For simplicity, we'll assume customer tier is passed as a header or query param.
        // In a real scenario, this would come from authentication context or a dedicated service.
        String customerTier = Optional.ofNullable(exchange.getRequest().getHeaders().getFirst("X-Customer-Tier"))
                               .orElse("FREE"); // Default to FREE tier

        // Use the injected CostEstimator
        BigDecimal estimatedCost = costEstimator.estimateCost(exchange, customerTier);

        // 2. Apply Cost-Aware Policy
        boolean allowed = true;
        String decisionReason = "ALLOW";

        if ("FREE".equalsIgnoreCase(customerTier) && estimatedCost.compareTo(FREE_TIER_MAX_COST) > 0) {
            allowed = false;
            decisionReason = "REJECTED_FREE_TIER_OVER_BUDGET";
            log.warn("Request rejected for FREE tier due to estimated cost ({}) exceeding limit ({})", estimatedCost, FREE_TIER_MAX_COST);
        } else if ("PREMIUM".equalsIgnoreCase(customerTier) && estimatedCost.compareTo(PREMIUM_TIER_MAX_COST) > 0) {
            // For premium, maybe we degrade instead of reject
            decisionReason = "DEGRADED_PREMIUM_TIER_OVER_BUDGET";
            log.warn("Request degraded for PREMIUM tier due to estimated cost ({}) exceeding limit ({})", estimatedCost, PREMIUM_TIER_MAX_COST);
            // We'll still allow it to pass but add a degradation header
            exchange.getRequest().mutate()
                    .header("X-Cost-Decision", decisionReason)
                    .build();
        }

        if (!allowed) {
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS); // Or FORBIDDEN
            return exchange.getResponse().setComplete();
        }

        // 3. Inject Cost Metadata into Request Headers for Downstream Services
        exchange.getRequest().mutate()
                .header("X-Estimated-Cost", estimatedCost.toPlainString() + " USD")
                .header("X-Budget-Remaining", MOCK_DAILY_BUDGET.subtract(estimatedCost).toPlainString() + " USD") // Simplified mock
                .header("X-Cost-Decision", decisionReason)
                .build();

        log.debug("Request for tier {} with estimated cost {}. Decision: {}", customerTier, estimatedCost, decisionReason);

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // This filter should run early in the chain to make cost decisions before routing
        return -1; // Higher priority (lower number)
    }
}
