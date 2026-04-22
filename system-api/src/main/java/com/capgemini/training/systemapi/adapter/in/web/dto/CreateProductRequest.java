package com.capgemini.training.systemapi.adapter.in.web.dto;

import com.capgemini.training.systemapi.application.port.in.CreateProductCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Day 8  — Inbound DTO for creating a product.
 * Day 9  — Bean Validation annotations on every field.
 * Day 10 — OpenAPI schema annotations.
 * OWASP A03 — Input validated before reaching domain.
 */
@Schema(description = "Request payload for creating a new product")
public record CreateProductRequest(
    @NotBlank @Size(min = 1, max = 200)
    @Schema(description = "Product name", example = "Premium Widget")
    String name,

    @NotNull @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
    @Schema(description = "Product price", example = "29.99")
    BigDecimal price,

    @NotNull
    @Schema(description = "Category ID", example = "1")
    Long categoryId,

    @Schema(description = "Supplier ID (optional)", example = "1")
    Long supplierId
) {
    public CreateProductCommand toCommand() {
        return new CreateProductCommand(name.trim(), price, categoryId, supplierId);
    }
}
