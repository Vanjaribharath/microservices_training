package com.capgemini.training.systemapi.adapter.in.web.dto;

import com.capgemini.training.systemapi.domain.model.Product;
import com.capgemini.training.systemapi.domain.model.ProductStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Day 8  — Outbound DTO — maps from domain Product.
 * Day 10 — OpenAPI schema enrichment.
 */
@Schema(description = "Product response payload")
public record ProductResponse(
    Long id,
    String name,
    BigDecimal price,
    ProductStatus status,
    Long categoryId,
    Long supplierId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
            product.id(),
            product.name(),
            product.price(),
            product.status(),
            product.categoryId(),
            product.supplierId(),
            product.createdAt(),
            product.updatedAt()
        );
    }
}
