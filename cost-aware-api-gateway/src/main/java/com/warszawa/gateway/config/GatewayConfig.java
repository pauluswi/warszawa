package com.warszawa.gateway.config;

import com.warszawa.gateway.filter.CostAwareFilter;
import com.warszawa.gateway.service.CostEstimator;
import com.warszawa.gateway.service.DefaultCostEstimator;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public CostEstimator costEstimator() {
        return new DefaultCostEstimator();
    }

    @Bean
    public CostAwareFilter costAwareFilter(CostEstimator costEstimator) {
        return new CostAwareFilter(costEstimator);
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder, CostAwareFilter costAwareFilter) {
        return builder.routes()
                .route("payment-route", r -> r.path("/payments/**")
                        .filters(f -> f.stripPrefix(1)
                                .filter(costAwareFilter)) // Apply our custom filter bean
                        .uri("lb://payment-orchestrator-service"))
                .build();
    }
}
