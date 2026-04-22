package com.capgemini.training.middleware.adapter.in.web.mapper;

import com.capgemini.training.middleware.adapter.in.web.dto.EnrichedProductResponse;
import com.capgemini.training.middleware.adapter.out.feign.dto.ProductDTO;
import com.capgemini.training.middleware.domain.model.EnrichedProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Day 15 — MapStruct mapper for DTO conversion.
 * Compile-time code generation: zero reflection overhead.
 * Replaces manual mapping boilerplate in service layer.
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    /**
     * Maps an EnrichedProduct domain object to its response DTO.
     * MapStruct generates the implementation at compile time.
     */
    @Mapping(target = "id",             source = "product.id")
    @Mapping(target = "name",           source = "product.name")
    @Mapping(target = "price",          source = "product.price")
    @Mapping(target = "status",         source = "product.status")
    @Mapping(target = "taxAmount",      source = "taxAmount")
    @Mapping(target = "displayLabel",   source = "displayLabel")
    @Mapping(target = "formattedPrice", source = "formattedPrice")
    EnrichedProductResponse toResponse(EnrichedProduct enrichedProduct);

    /**
     * Maps a raw ProductDTO to EnrichedProductResponse (used for simple pass-through).
     */
    @Mapping(target = "taxAmount",      expression = "java(calculateTax(dto.price()))")
    @Mapping(target = "displayLabel",   expression = "java(buildLabel(dto))")
    @Mapping(target = "formattedPrice", expression = "java(formatPrice(dto.price()))")
    EnrichedProductResponse fromProductDTO(ProductDTO dto);

    default BigDecimal calculateTax(BigDecimal price) {
        if (price == null) return BigDecimal.ZERO;
        return price.multiply(new BigDecimal("0.18"))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    default String buildLabel(ProductDTO dto) {
        return "[" + dto.status() + "] " + dto.name().toUpperCase();
    }

    default String formatPrice(BigDecimal price) {
        if (price == null) return "₹0.00";
        return "₹" + String.format("%.2f", price);
    }
}
