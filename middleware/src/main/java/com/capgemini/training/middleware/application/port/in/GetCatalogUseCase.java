package com.capgemini.training.middleware.application.port.in;

import com.capgemini.training.middleware.domain.model.CatalogOverview;

/**
 * Day 12 — Inbound Port for catalog aggregation use case.
 */
public interface GetCatalogUseCase {
    CatalogOverview getOverview();
}
