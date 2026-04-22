package com.capgemini.training.systemapi.domain.model;

import java.time.LocalDateTime;

/**
 * Category domain entity — Pure Java record. Zero framework dependencies.
 * Day 3 — Clean Architecture: domain.model has NO @Entity, NO Spring annotations.
 */
public record Category(
    Long id,
    String name,
    String description,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
