package com.capgemini.training.systemapi.adapter.in.web;

import com.capgemini.training.systemapi.adapter.out.persistence.SupplierJpaEntity;
import com.capgemini.training.systemapi.adapter.out.persistence.SupplierJpaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

/**
 * Day 8 — Supplier REST controller.
 */
@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
@Tag(name = "Suppliers", description = "Supplier management")
public class SupplierController {

    private final SupplierJpaRepository supplierRepo;

    @GetMapping
    public List<SupplierJpaEntity> list() { return supplierRepo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<SupplierJpaEntity> getById(@PathVariable Long id) {
        return supplierRepo.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<SupplierJpaEntity> create(@RequestBody SupplierCreateRequest req) {
        SupplierJpaEntity entity = SupplierJpaEntity.builder()
            .name(req.name()).email(req.email()).phone(req.phone()).build();
        SupplierJpaEntity saved = supplierRepo.save(entity);
        return ResponseEntity
            .created(URI.create("/api/v1/suppliers/" + saved.getId()))
            .body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!supplierRepo.existsById(id)) return ResponseEntity.notFound().build();
        supplierRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public record SupplierCreateRequest(
        @NotBlank String name, String email, String phone
    ) {}
}
