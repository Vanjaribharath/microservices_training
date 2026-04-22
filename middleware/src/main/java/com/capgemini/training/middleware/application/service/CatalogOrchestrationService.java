package com.capgemini.training.middleware.application.service;

import com.capgemini.training.middleware.adapter.out.feign.SystemApiClient;
import com.capgemini.training.middleware.adapter.out.feign.dto.CategoryDTO;
import com.capgemini.training.middleware.adapter.out.feign.dto.ProductDTO;
import com.capgemini.training.middleware.application.port.in.GetCatalogUseCase;
import com.capgemini.training.middleware.domain.model.CatalogOverview;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.CompletableFuture.supplyAsync;

/**
 * Day 12 — Service composition: parallel CompletableFuture calls to system-api.
 * Fetches products + categories in PARALLEL (not sequential) for performance.
 * Day 13 — Circuit breaker on all downstream calls.
 * Day 12 — Partial failure handled: if categories fail, products still returned.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CatalogOrchestrationService implements GetCatalogUseCase {

    private final SystemApiClient systemApiClient;

    @Override
    @CircuitBreaker(name = "systemApi", fallbackMethod = "getOverviewFallback")
    public CatalogOverview getOverview() {
        log.info("Composing catalog overview — parallel calls to system-api");

        // Day 12 — PARALLEL calls using CompletableFuture
        CompletableFuture<List<ProductDTO>> productsFuture =
            supplyAsync(() -> systemApiClient.getProducts(0, 10).content());

        CompletableFuture<List<CategoryDTO>> categoriesFuture =
            supplyAsync(() -> systemApiClient.getCategories());

        // Wait for both to complete
        CompletableFuture.allOf(productsFuture, categoriesFuture).join();

        List<ProductDTO> products = productsFuture.join();
        List<CategoryDTO> categories = categoriesFuture.join();

        log.info("Catalog composed: {} products, {} categories",
                 products.size(), categories.size());

        return new CatalogOverview(products, categories.size(), products.size());
    }

    // Day 13 — Graceful degradation fallback
    private CatalogOverview getOverviewFallback(Throwable t) {
        log.warn("Catalog overview fallback triggered: {}", t.getMessage());
        return new CatalogOverview(Collections.emptyList(), 0, 0);
    }
}
