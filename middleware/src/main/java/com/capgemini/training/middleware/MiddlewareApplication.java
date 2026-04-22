package com.capgemini.training.middleware;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Day 2  — Spring Boot 3.2 application entry point for Middleware.
 * Day 11 — @EnableFeignClients scans for @FeignClient interfaces.
 */
@SpringBootApplication
@EnableFeignClients
public class MiddlewareApplication {
    public static void main(String[] args) {
        SpringApplication.run(MiddlewareApplication.class, args);
    }
}
