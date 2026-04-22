package com.capgemini.training.middleware.adapter.in.web.dto;

import org.slf4j.MDC;
import java.time.Instant;

/**
 * Day 15 — Consistent response envelope for all middleware endpoints.
 * Every response wraps data with metadata: correlationId + timestamp.
 * Visible in every API call — traceability from the very first look.
 */
public record ApiResponse<T>(
    T data,
    ResponseMetadata metadata
) {
    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data, ResponseMetadata.now());
    }

    public record ResponseMetadata(
        String correlationId,
        Instant timestamp,
        String service
    ) {
        public static ResponseMetadata now() {
            return new ResponseMetadata(
                MDC.get("correlationId"),
                Instant.now(),
                "middleware"
            );
        }
    }
}
