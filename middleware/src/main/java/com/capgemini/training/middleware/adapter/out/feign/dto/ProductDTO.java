package com.capgemini.training.middleware.adapter.out.feign.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Day 11 — DTO representing the response from system-api's Product endpoint.
 * Middleware has its OWN DTOs — never shares with system-api.
 * Loose coupling: if system-api changes internally, only this DTO needs updating.
 */
public record ProductDTO(
    Long id,
    String name,
    BigDecimal price,
    String status,
    Long categoryId,
    Long supplierId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
