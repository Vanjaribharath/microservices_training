package com.capgemini.training.systemapi.application.port.in;

import com.capgemini.training.systemapi.domain.model.Product;

/**
 * Inbound Port — CreateProductUseCase.
 * Day 3 — Hexagonal Architecture: Interface Segregation.
 * One use case per interface. Controller depends on this, not the service.
 */
public interface CreateProductUseCase {
    Product create(CreateProductCommand command);
    Product update(Long id, UpdateProductCommand command);
    void delete(Long id);
}
