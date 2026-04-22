package com.capgemini.training.middleware.adapter.in.web.dto;

import com.capgemini.training.middleware.adapter.out.feign.dto.ProductDTO;
import com.capgemini.training.middleware.domain.model.CatalogOverview;
import java.util.List;

/**
 * Day 12/15 — Catalog overview response DTO.
 */
public record CatalogOverviewResponse(
    List<ProductDTO> featuredProducts,
    int categoryCount,
    long totalProducts
) {
    public static CatalogOverviewResponse from(CatalogOverview overview) {
        return new CatalogOverviewResponse(
            overview.featuredProducts(),
            overview.categoryCount(),
            overview.totalProducts()
        );
    }
}
