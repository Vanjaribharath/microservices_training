package com.capgemini.training.middleware.adapter.out.feign.dto;

import java.math.BigDecimal;

/**
 * Day 11 — DTO for sending create-product requests to system-api via Feign.
 */
public record CreateProductDTO(String name, BigDecimal price,
                                Long categoryId, Long supplierId) {}
