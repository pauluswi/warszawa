package com.warszawa.orchestrator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient // Enables service registration and discovery with Eureka
public class PaymentOrchestratorServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentOrchestratorServiceApplication.class, args);
    }

}
