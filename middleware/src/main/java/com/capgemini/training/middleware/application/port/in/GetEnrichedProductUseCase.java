package com.capgemini.training.middleware.application.port.in;

import com.capgemini.training.middleware.domain.model.EnrichedProduct;

/**
 * Day 3 — Inbound Port for middleware enrichment use case.
 * Day 11 — Middleware service implements this.
 */
public interface GetEnrichedProductUseCase {
    EnrichedProduct getEnriched(Long id);
}
