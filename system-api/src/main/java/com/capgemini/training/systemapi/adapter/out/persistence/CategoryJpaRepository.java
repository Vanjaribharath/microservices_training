package com.capgemini.training.systemapi.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Day 8 — Spring Data JPA Repository for categories.
 */
public interface CategoryJpaRepository
        extends JpaRepository<CategoryJpaEntity, Long> {
    Optional<CategoryJpaEntity> findByName(String name);
}
