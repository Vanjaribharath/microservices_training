package com.capgemini.training.systemapi.domain.model;

import java.time.LocalDateTime;

/**
 * Supplier domain entity — Pure Java record. Zero framework dependencies.
 * Day 3 — Clean Architecture: domain.model has NO Spring, NO JPA annotations.
 */
public record Supplier(
    Long id,
    String name,
    String email,
    String phone,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
