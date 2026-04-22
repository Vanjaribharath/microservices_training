package com.capgemini.training.systemapi.adapter.out.persistence;

import com.capgemini.training.systemapi.application.port.out.LoadProductPort;
import com.capgemini.training.systemapi.application.port.out.SaveProductPort;
import com.capgemini.training.systemapi.domain.model.Product;
import com.capgemini.training.systemapi.domain.model.ProductStatus;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Day 3 — Outbound Adapter: implements persistence ports.
 * Bridges domain model ↔ JPA entities. Service never sees JPA.
 */
@Component
@RequiredArgsConstructor
public class ProductPersistenceAdapter
        implements SaveProductPort, LoadProductPort {

    private final ProductJpaRepository productRepo;
    private final CategoryJpaRepository categoryRepo;
    private final SupplierJpaRepository supplierRepo;

    // ─── SAVE ───

    @Override
    public Product save(Product product) {
        CategoryJpaEntity category = categoryRepo.findById(product.categoryId())
            .orElseThrow(() -> new EntityNotFoundException(
                "Category not found: " + product.categoryId()));

        SupplierJpaEntity supplier = null;
        if (product.supplierId() != null) {
            supplier = supplierRepo.findById(product.supplierId())
                .orElseThrow(() -> new EntityNotFoundException(
                    "Supplier not found: " + product.supplierId()));
        }

        ProductJpaEntity entity = ProductJpaEntity.builder()
            .id(product.id())
            .name(product.name())
            .price(product.price())
            .status(product.status() != null ? product.status() : ProductStatus.ACTIVE)
            .category(category)
            .supplier(supplier)
            .build();

        return toDomain(productRepo.save(entity));
    }

    @Override
    public void deleteById(Long id) {
        productRepo.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return productRepo.existsById(id);
    }

    // ─── LOAD ───

    @Override
    public Optional<Product> findById(Long id) {
        return productRepo.findById(id).map(this::toDomain);
    }

    @Override
    public Page<Product> findAll(Pageable pageable) {
        return productRepo.findAll(pageable).map(this::toDomain);
    }

    @Override
    public Page<Product> findByStatus(ProductStatus status, Pageable pageable) {
        return productRepo.findByStatus(status, pageable).map(this::toDomain);
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return productRepo.findByCategoryId(categoryId)
            .stream().map(this::toDomain).toList();
    }

    @Override
    public Page<Product> search(String query, Pageable pageable) {
        return productRepo.search(query, pageable).map(this::toDomain);
    }

    // ─── MAPPER (Day 6 — bridge JPA ↔ domain) ───

    private Product toDomain(ProductJpaEntity e) {
        return new Product(
            e.getId(),
            e.getName(),
            e.getPrice(),
            e.getStatus(),
            e.getCategory() != null ? e.getCategory().getId() : null,
            e.getSupplier() != null ? e.getSupplier().getId() : null,
            e.getCreatedAt(),
            e.getUpdatedAt()
        );
    }
}
