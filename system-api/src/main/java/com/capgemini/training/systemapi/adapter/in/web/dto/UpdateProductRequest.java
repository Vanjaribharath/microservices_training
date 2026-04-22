package com.capgemini.training.systemapi.adapter.in.web.dto;

import com.capgemini.training.systemapi.application.port.in.UpdateProductCommand;
import com.capgemini.training.systemapi.domain.model.ProductStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * Day 8 — Inbound DTO for updating a product (partial update allowed).
 * Day 9 — Bean Validation.
 */
@Schema(description = "Request payload for updating a product")
public record UpdateProductRequest(
    @Size(min = 1, max = 200)
    String name,

    @DecimalMin(value = "0.01")
    BigDecimal price,

    ProductStatus status,

    Long categoryId,

    Long supplierId
) {
    public UpdateProductCommand toCommand() {
        return new UpdateProductCommand(name, price, status, categoryId, supplierId);
    }
}
