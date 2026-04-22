package com.capgemini.training.middleware.adapter.out.feign;

import feign.Logger;
import feign.Request;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

/**
 * Day 11 — Feign client configuration.
 * Timeouts: 3s connect, 5s read.
 * Logging level: FULL in dev (shows request/response bodies).
 * ErrorDecoder: translates HTTP errors to middleware exceptions.
 */
public class FeignClientConfig {

    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;  // Log headers + body in dev
    }

    @Bean
    public Request.Options feignOptions() {
        return new Request.Options(
            3, TimeUnit.SECONDS,   // Connect timeout
            5, TimeUnit.SECONDS,   // Read timeout
            true                   // Follow redirects
        );
    }

    @Bean
    public ErrorDecoder feignErrorDecoder() {
        return (methodKey, response) -> {
            int status = response.status();
            String reason = response.reason() != null ? response.reason() : "Unknown";

            return switch (status) {
                case 400 -> new IllegalArgumentException(
                    "Bad request to system-api [" + methodKey + "]: " + reason);
                case 404 -> new jakarta.persistence.EntityNotFoundException(
                    "Resource not found in system-api [" + methodKey + "]: " + reason);
                case 503 -> new feign.RetryableException(
                    status, "system-api unavailable: " + reason,
                    feign.Request.HttpMethod.GET, (Long) null, null);
                default  -> new RuntimeException(
                    "system-api error " + status + " [" + methodKey + "]: " + reason);
            };
        };
    }
}
