package com.capgemini.training.systemapi.adapter.out.persistence;

import com.capgemini.training.systemapi.domain.model.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Day 8 — Spring Data JPA Repository for products.
 * Custom queries for search and filtering.
 * OWASP A03 — All queries use JPA parameters (no string concatenation SQL).
 */
public interface ProductJpaRepository
        extends JpaRepository<ProductJpaEntity, Long> {

    Page<ProductJpaEntity> findByStatus(ProductStatus status, Pageable pageable);

    List<ProductJpaEntity> findByCategoryId(Long categoryId);

    // Day 8 — JPQL with parameterized query (OWASP: no injection)
    @Query("SELECT p FROM ProductJpaEntity p " +
           "WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<ProductJpaEntity> search(@Param("q") String query, Pageable pageable);
}
