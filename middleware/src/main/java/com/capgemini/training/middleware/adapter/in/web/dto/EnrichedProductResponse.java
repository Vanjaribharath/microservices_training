package com.capgemini.training.middleware.adapter.in.web.dto;

import com.capgemini.training.middleware.adapter.out.feign.dto.ProductDTO;
import com.capgemini.training.middleware.domain.model.EnrichedProduct;
import java.math.BigDecimal;

/**
 * Day 15 — Middleware-specific response DTO.
 * Adds middleware-computed fields (tax, displayLabel, formattedPrice) to product.
 */
public record EnrichedProductResponse(
    Long id, String name, BigDecimal price, String status,
    BigDecimal taxAmount, String displayLabel, String formattedPrice
) {
    public static EnrichedProductResponse from(EnrichedProduct ep) {
        ProductDTO p = ep.product();
        return new EnrichedProductResponse(
            p.id(), p.name(), p.price(), p.status(),
            ep.taxAmount(), ep.displayLabel(), ep.formattedPrice()
        );
    }
}
