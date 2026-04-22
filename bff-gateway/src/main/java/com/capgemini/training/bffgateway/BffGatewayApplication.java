package com.capgemini.training.bffgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 2  — Spring Boot 3.2 application entry point for BFF Gateway.
 * Day 16 — Spring Cloud Gateway is REACTIVE (WebFlux / Netty).
 *           CRITICAL: Do NOT add spring-boot-starter-web (conflicts with reactive).
 */
@SpringBootApplication
public class BffGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(BffGatewayApplication.class, args);
    }
}
