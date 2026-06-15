package com.warszawa.gateway.config;

import com.warszawa.gateway.filter.CostAwareFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    // No longer autowiring, as CostAwareFilter is not a @Component
    // private final CostAwareFilter costAwareFilter;

    // public GatewayConfig(CostAwareFilter costAwareFilter) {
    //     this.costAwareFilter = costAwareFilter;
    // }

    @Bean
    public CostAwareFilter costAwareFilter() {
        return new CostAwareFilter();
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
