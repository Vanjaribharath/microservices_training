package com.capgemini.training.systemapi.adapter.in.web;

import com.capgemini.training.systemapi.adapter.in.web.dto.CreateProductRequest;
import com.capgemini.training.systemapi.adapter.in.web.dto.ProductResponse;
import com.capgemini.training.systemapi.adapter.in.web.dto.UpdateProductRequest;
import com.capgemini.training.systemapi.application.port.in.CreateProductUseCase;
import com.capgemini.training.systemapi.application.port.in.GetProductUseCase;
import com.capgemini.training.systemapi.domain.model.ProductStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Day 8  — Full CRUD REST controller. Calls inbound ports (not services directly).
 * Day 9  — @Valid triggers Bean Validation on request bodies.
 * Day 10 — OpenAPI annotations for Swagger UI documentation.
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product management API — Layer 3 (System API)")
public class ProductController {

    private final CreateProductUseCase createUseCase;
    private final GetProductUseCase getUseCase;

    // ─── POST /api/v1/products ───────────────────────────────
    @PostMapping
    @Operation(summary = "Create a new product", responses = {
        @ApiResponse(responseCode = "201", description = "Product created"),
        @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    public ResponseEntity<ProductResponse> create(
            @Valid @RequestBody CreateProductRequest request) {
        var product = createUseCase.create(request.toCommand());
        return ResponseEntity
            .created(URI.create("/api/v1/products/" + product.id()))
            .body(ProductResponse.from(product));
    }

    // ─── GET /api/v1/products ────────────────────────────────
    @GetMapping
    @Operation(summary = "List all products with pagination")
    public Page<ProductResponse> list(Pageable pageable) {
        return getUseCase.list(pageable).map(ProductResponse::from);
    }

    // ─── GET /api/v1/products/{id} ───────────────────────────
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ProductResponse getById(@PathVariable Long id) {
        return ProductResponse.from(getUseCase.getById(id));
    }

    // ─── GET /api/v1/products/status/{status} ────────────────
    @GetMapping("/status/{status}")
    @Operation(summary = "Get products by status")
    public Page<ProductResponse> byStatus(
            @PathVariable ProductStatus status, Pageable pageable) {
        return getUseCase.findByStatus(status, pageable).map(ProductResponse::from);
    }

    // ─── GET /api/v1/products/category/{categoryId} ──────────
    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category")
    public List<ProductResponse> byCategory(@PathVariable Long categoryId) {
        return getUseCase.findByCategoryId(categoryId)
            .stream().map(ProductResponse::from).toList();
    }

    // ─── GET /api/v1/products/search?q=... ───────────────────
    @GetMapping("/search")
    @Operation(summary = "Search products by name")
    public Page<ProductResponse> search(
            @RequestParam String q, Pageable pageable) {
        return getUseCase.search(q, pageable).map(ProductResponse::from);
    }

    // ─── PUT /api/v1/products/{id} ───────────────────────────
    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public ProductResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request) {
        return ProductResponse.from(createUseCase.update(id, request.toCommand()));
    }

    // ─── DELETE /api/v1/products/{id} ───────────────────────
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a product", responses = {
        @ApiResponse(responseCode = "204", description = "Deleted"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public void delete(@PathVariable Long id) {
        createUseCase.delete(id);
    }
}
