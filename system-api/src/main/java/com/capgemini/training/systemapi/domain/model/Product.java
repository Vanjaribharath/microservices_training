package com.capgemini.training.systemapi.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product domain entity — Pure Java record. Zero framework dependencies.
 * Day 3 — Clean Architecture / Hexagonal: Domain is framework-agnostic.
 * Day 6 — Domain model is separate from JPA entity.
 * Compact constructor enforces business invariants.
 */
public record Product(
    Long id,
    String name,
    BigDecimal price,
    ProductStatus status,
    Long categoryId,
    Long supplierId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    // Domain validation — business rule enforced at domain level
    public Product {
        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "Product price cannot be negative. Provided: " + price);
        }
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
    }
}
