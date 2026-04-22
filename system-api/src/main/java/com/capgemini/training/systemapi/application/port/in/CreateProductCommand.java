package com.capgemini.training.systemapi.application.port.in;

import java.math.BigDecimal;

/**
 * Command object — carries data from adapter to use case.
 * Day 3 — Clean Architecture: Commands are pure data carriers, no framework.
 */
public record CreateProductCommand(
    String name,
    BigDecimal price,
    Long categoryId,
    Long supplierId
) {}
