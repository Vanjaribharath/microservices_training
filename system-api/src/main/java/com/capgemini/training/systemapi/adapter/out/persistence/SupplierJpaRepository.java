package com.capgemini.training.systemapi.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Day 8 — Spring Data JPA Repository for suppliers.
 */
public interface SupplierJpaRepository
        extends JpaRepository<SupplierJpaEntity, Long> {}
