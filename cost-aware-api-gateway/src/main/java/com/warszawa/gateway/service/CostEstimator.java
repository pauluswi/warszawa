package com.warszawa.gateway.service;

import org.springframework.web.server.ServerWebExchange;

import java.math.BigDecimal;

public interface CostEstimator {
    BigDecimal estimateCost(ServerWebExchange exchange, String customerTier);
}
