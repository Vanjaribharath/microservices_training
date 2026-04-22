package com.capgemini.training.middleware.adapter.in.web;

import com.capgemini.training.middleware.adapter.in.web.dto.ApiResponse;
import com.capgemini.training.middleware.adapter.out.feign.SystemApiClient;
import com.capgemini.training.middleware.adapter.out.feign.dto.CreateProductDTO;
import com.capgemini.training.middleware.adapter.out.feign.dto.PageDTO;
import com.capgemini.training.middleware.adapter.out.feign.dto.ProductDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Collections;

/**
 * Day 11 — Middleware Product Controller.
 *
 * FIXES the BFF → Middleware 500 error:
 * BFF Gateway routes /api/v1/products/** → Middleware (port 8082).
 * This controller receives those calls and delegates to system-api via Feign.
 *
 * This is the correct 3-layer pattern:
 *   Client → BFF Gateway → Middleware → System API → DB
 *
 * Day 13 — Circuit breaker on all Feign calls.
 * Day 15 — ApiResponse envelope on all responses.
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Products (via Middleware)", description = "Product CRUD delegated to System API")
public class ProductController {

    private final SystemApiClient systemApiClient;

    // ─── GET /api/v1/products ──── (paginated list) ──────────
    @GetMapping
    @Operation(summary = "List products — delegates to System API")
    @CircuitBreaker(name = "systemApi", fallbackMethod = "listFallback")
    public ApiResponse<PageDTO<ProductDTO>> list(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Middleware: GET /api/v1/products page={} size={}", page, size);
        return ApiResponse.of(systemApiClient.getProducts(page, size));
    }

    private ApiResponse<PageDTO<ProductDTO>> listFallback(
            int page, int size, Throwable t) {
        log.warn("Products list fallback: {}", t.getMessage());
        return ApiResponse.of(new PageDTO<>(Collections.emptyList(), 0, 0, 0, size));
    }

    // ─── GET /api/v1/products/{id} ───────────────────────────
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID — delegates to System API")
    @CircuitBreaker(name = "systemApi", fallbackMethod = "getByIdFallback")
    public ApiResponse<ProductDTO> getById(@PathVariable Long id) {
        log.info("Middleware: GET /api/v1/products/{}", id);
        return ApiResponse.of(systemApiClient.getProductById(id));
    }

    private ApiResponse<ProductDTO> getByIdFallback(Long id, Throwable t) {
        log.warn("Product getById fallback for id={}: {}", id, t.getMessage());
        return ApiResponse.of(new ProductDTO(id, "Unavailable", BigDecimal.ZERO,
            "UNKNOWN", null, null, null, null));
    }

    // ─── POST /api/v1/products ─── (create) ──────────────────
    @PostMapping
    @Operation(summary = "Create product — delegates to System API")
    @CircuitBreaker(name = "systemApi", fallbackMethod = "createFallback")
    public ResponseEntity<ApiResponse<ProductDTO>> create(
            @RequestBody CreateProductRequest req) {
        log.info("Middleware: POST /api/v1/products name={}", req.name());

        // Validate required fields before calling downstream
        if (req.name() == null || req.name().isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        if (req.price() == null || req.price().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Product price must be greater than 0");
        }
        if (req.categoryId() == null) {
            throw new IllegalArgumentException("categoryId is required");
        }

        CreateProductDTO dto = new CreateProductDTO(
            req.name().trim(), req.price(), req.categoryId(), req.supplierId());

        ProductDTO created = systemApiClient.createProduct(dto);
        return ResponseEntity
            .created(URI.create("/api/v1/products/" + created.id()))
            .body(ApiResponse.of(created));
    }

    private ResponseEntity<ApiResponse<ProductDTO>> createFallback(
            CreateProductRequest req, Throwable t) {
        log.warn("Product create fallback: {}", t.getMessage());
        throw new RuntimeException("System API unavailable: " + t.getMessage());
    }

    // ─── Request DTO (middleware-specific, no sharing) ───────
    public record CreateProductRequest(
        @NotBlank String name,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        @NotNull Long categoryId,
        Long supplierId
    ) {}
}
