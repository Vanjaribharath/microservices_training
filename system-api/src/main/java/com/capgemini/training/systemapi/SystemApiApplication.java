package com.capgemini.training.systemapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Day 2  — Spring Boot 3.2 application entry point.
 * Day 6  — @EnableJpaAuditing for @CreatedDate/@LastModifiedDate.
 */
@SpringBootApplication
@EnableJpaAuditing
public class SystemApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(SystemApiApplication.class, args);
    }
}
