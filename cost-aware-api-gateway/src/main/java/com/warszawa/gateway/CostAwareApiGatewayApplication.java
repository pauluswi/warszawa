package com.warszawa.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient // Optional, if you plan to use a discovery service like Eureka
public class CostAwareApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(CostAwareApiGatewayApplication.class, args);
    }

}
