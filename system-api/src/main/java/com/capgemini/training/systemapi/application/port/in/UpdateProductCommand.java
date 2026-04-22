package com.capgemini.training.systemapi.application.port.in;

import java.math.BigDecimal;
import com.capgemini.training.systemapi.domain.model.ProductStatus;

/**
 * Command for updating an existing product.
 * Day 3 — Clean Architecture / Hexagonal.
 */
public record UpdateProductCommand(
    String name,
    BigDecimal price,
    ProductStatus status,
    Long categoryId,
    Long supplierId
) {}
