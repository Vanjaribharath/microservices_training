package com.capgemini.training.middleware.domain.model;

import com.capgemini.training.middleware.adapter.out.feign.dto.ProductDTO;
import java.math.BigDecimal;

/**
 * Middleware domain model — enriched product with business calculations.
 * Day 12 — Middleware adds value: tax, display label, formatted price.
 * Day 3  — No framework dependencies in domain.
 */
public record EnrichedProduct(
    ProductDTO product,
    BigDecimal taxAmount,
    String displayLabel,
    String formattedPrice
) {}
