package com.capgemini.training.middleware.adapter.in.web;

import com.capgemini.training.middleware.adapter.in.web.dto.*;
import com.capgemini.training.middleware.application.port.in.GetCatalogUseCase;
import com.capgemini.training.middleware.application.port.in.GetEnrichedProductUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Day 11 — Middleware REST controller: calls inbound ports (not services directly).
 * Day 12 — /catalog/overview aggregates multiple downstream calls.
 * Day 15 — All responses wrapped in ApiResponse envelope.
 * Day 10 — OpenAPI annotations for Swagger UI at :8082/swagger-ui.html
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Catalog", description = "Middleware — Layer 2: Business Orchestration")
public class CatalogController {

    private final GetEnrichedProductUseCase enrichedUseCase;
    private final GetCatalogUseCase catalogUseCase;

    // Day 11 — Single enriched product with tax/label (middleware value-add)
    @GetMapping("/catalog/products/{id}")
    @Operation(summary = "Get enriched product with tax calculation and display label")
    public ApiResponse<EnrichedProductResponse> getEnrichedProduct(@PathVariable Long id) {
        return ApiResponse.of(EnrichedProductResponse.from(
            enrichedUseCase.getEnriched(id)));
    }

    // Day 12 — Catalog overview: parallel composition
    @GetMapping("/catalog/overview")
    @Operation(summary = "Get catalog overview — parallel fetch from system-api")
    public ApiResponse<CatalogOverviewResponse> getCatalogOverview() {
        return ApiResponse.of(CatalogOverviewResponse.from(
            catalogUseCase.getOverview()));
    }
}
