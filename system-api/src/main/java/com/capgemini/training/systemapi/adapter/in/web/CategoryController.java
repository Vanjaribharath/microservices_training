package com.capgemini.training.systemapi.adapter.in.web;

import com.capgemini.training.systemapi.adapter.out.persistence.CategoryJpaEntity;
import com.capgemini.training.systemapi.adapter.out.persistence.CategoryJpaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;

/**
 * Day 8 — Category REST controller. GET + POST + DELETE.
 * Day 9 — Validation on request body.
 */
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Product category management")
public class CategoryController {

    private final CategoryJpaRepository categoryRepo;

    @GetMapping
    @Operation(summary = "List all categories")
    public List<CategoryJpaEntity> list() {
        return categoryRepo.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<CategoryJpaEntity> getById(@PathVariable Long id) {
        return categoryRepo.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new category")
    public ResponseEntity<CategoryJpaEntity> create(@RequestBody CategoryCreateRequest req) {
        CategoryJpaEntity entity = CategoryJpaEntity.builder()
            .name(req.name())
            .description(req.description())
            .build();
        CategoryJpaEntity saved = categoryRepo.save(entity);
        return ResponseEntity
            .created(URI.create("/api/v1/categories/" + saved.getId()))
            .body(saved);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a category")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!categoryRepo.existsById(id)) return ResponseEntity.notFound().build();
        categoryRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public record CategoryCreateRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description
    ) {}
}
