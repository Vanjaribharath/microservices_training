package com.capgemini.training.systemapi.application.port.out;

import com.capgemini.training.systemapi.domain.model.Product;

/**
 * Outbound Port — SaveProductPort.
 * Day 3 — SOLID (D): Domain service depends on this abstraction, not JPA.
 * JPA adapter implements this. Domain never sees JPA.
 */
public interface SaveProductPort {
    Product save(Product product);
    void deleteById(Long id);
    boolean existsById(Long id);
}
