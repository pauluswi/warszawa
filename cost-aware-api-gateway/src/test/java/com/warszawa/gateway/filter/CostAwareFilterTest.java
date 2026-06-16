package com.warszawa.gateway.filter;

import com.warszawa.gateway.service.CostEstimator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CostAwareFilterTest {

    private CostAwareFilter costAwareFilter;
    @Mock
    private CostEstimator mockCostEstimator; // Mock the CostEstimator
    private GatewayFilterChain filterChain;

    @BeforeEach
    void setUp() {
        costAwareFilter = new CostAwareFilter(mockCostEstimator); // Inject the mock
        filterChain = mock(GatewayFilterChain.class);
    }

    @Test
    @DisplayName("Should allow FREE tier request when estimated cost is below threshold")
    void shouldAllowFreeTierBelowThreshold() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/payments")
                .header("X-Customer-Tier", "FREE")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        // Mock the cost estimator to return a value below the FREE_TIER_MAX_COST (0.01)
        when(mockCostEstimator.estimateCost(any(), eq("FREE"))).thenReturn(new BigDecimal("0.005"));
        when(filterChain.filter(any())).thenReturn(Mono.empty()); // Stub filterChain here

        Mono<Void> result = costAwareFilter.filter(exchange, filterChain);

        StepVerifier.create(result)
                .expectComplete()
                .verify();

        assertThat(exchange.getResponse().getStatusCode()).isNull(); // No status set means allowed
        assertThat(exchange.getRequest().getHeaders().getFirst("X-Estimated-Cost")).isEqualTo("0.005 USD");
        assertThat(exchange.getRequest().getHeaders().getFirst("X-Cost-Decision")).isEqualTo("ALLOW");
    }

    @Test
    @DisplayName("Should reject FREE tier request when estimated cost is above threshold")
    void shouldRejectFreeTierAboveThreshold() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/payments/large")
                .header("X-Customer-Tier", "FREE")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        // Mock the cost estimator to return a value above the FREE_TIER_MAX_COST (0.01)
        when(mockCostEstimator.estimateCost(any(), eq("FREE"))).thenReturn(new BigDecimal("0.015"));

        Mono<Void> result = costAwareFilter.filter(exchange, filterChain);

        StepVerifier.create(result)
                .expectComplete()
                .verify();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        // Decision header is not set if rejected early
        assertThat(exchange.getRequest().getHeaders().getFirst("X-Cost-Decision")).isNull();
    }

    @Test
    @DisplayName("Should allow PREMIUM tier request when estimated cost is below threshold")
    void shouldAllowPremiumTierBelowThreshold() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/payments")
                .header("X-Customer-Tier", "PREMIUM")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        // Mock the cost estimator to return a value below the PREMIUM_TIER_MAX_COST (0.05)
        when(mockCostEstimator.estimateCost(any(), eq("PREMIUM"))).thenReturn(new BigDecimal("0.03"));
        when(filterChain.filter(any())).thenReturn(Mono.empty()); // Stub filterChain here

        Mono<Void> result = costAwareFilter.filter(exchange, filterChain);

        StepVerifier.create(result)
                .expectComplete()
                .verify();

        assertThat(exchange.getResponse().getStatusCode()).isNull();
        assertThat(exchange.getRequest().getHeaders().getFirst("X-Estimated-Cost")).isEqualTo("0.03 USD");
        assertThat(exchange.getRequest().getHeaders().getFirst("X-Cost-Decision")).isEqualTo("ALLOW");
    }

    @Test
    @DisplayName("Should degrade PREMIUM tier request when estimated cost is above threshold")
    void shouldDegradePremiumTierAboveThreshold() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/payments/very-large")
                .header("X-Customer-Tier", "PREMIUM")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        // Mock the cost estimator to return a value above the PREMIUM_TIER_MAX_COST (0.05)
        when(mockCostEstimator.estimateCost(any(), eq("PREMIUM"))).thenReturn(new BigDecimal("0.06"));
        when(filterChain.filter(any())).thenReturn(Mono.empty()); // Stub filterChain here

        Mono<Void> result = costAwareFilter.filter(exchange, filterChain);

        StepVerifier.create(result)
                .expectComplete()
                .verify();

        assertThat(exchange.getResponse().getStatusCode()).isNull(); // Still allowed, not rejected
        assertThat(exchange.getRequest().getHeaders().getFirst("X-Estimated-Cost")).isEqualTo("0.06 USD");
        assertThat(exchange.getRequest().getHeaders().getFirst("X-Cost-Decision")).isEqualTo("DEGRADED_PREMIUM_TIER_OVER_BUDGET");
    }

    @Test
    @DisplayName("Should treat request as FREE tier by default if no X-Customer-Tier header")
    void shouldDefaultToFreeTier() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/payments/large")
                .build(); // No X-Customer-Tier header
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        // Mock the cost estimator to return a value above the FREE_TIER_MAX_COST (0.01) for the default "FREE" tier
        when(mockCostEstimator.estimateCost(any(), eq("FREE"))).thenReturn(new BigDecimal("0.012"));

        Mono<Void> result = costAwareFilter.filter(exchange, filterChain);

        StepVerifier.create(result)
                .expectComplete()
                .verify();

        // Should be rejected as default (FREE) tier with high cost
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(exchange.getRequest().getHeaders().getFirst("X-Cost-Decision")).isNull();
    }
}