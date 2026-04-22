package com.capgemini.training.middleware.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Day 15 — Swagger UI for middleware at http://localhost:8082/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI middlewareOpenAPI() {
        return new OpenAPI().info(new Info()
            .title("Middleware API — Layer 2")
            .version("1.0.0")
            .description("Business orchestration layer: OpenFeign, Resilience4j, " +
                         "parallel composition. Capgemini 30-Day Training."));
    }
}
