////package com.capgemini.training.systemapi.application.service;
////
////import com.capgemini.training.systemapi.application.port.in.*;
////import com.capgemini.training.systemapi.application.port.out.LoadProductPort;
////import com.capgemini.training.systemapi.application.port.out.SaveProductPort;
////import com.capgemini.training.systemapi.domain.model.Product;
////import com.capgemini.training.systemapi.domain.model.ProductStatus;
////import jakarta.persistence.EntityNotFoundException;
////import lombok.RequiredArgsConstructor;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.data.domain.Page;
////import org.springframework.data.domain.Pageable;
////import org.springframework.stereotype.Service;
////import org.springframework.transaction.annotation.Transactional;
////
////import java.time.LocalDateTime;
////import java.util.List;
////
/////**
//// * ProductService — Application Service implementing Inbound Ports.
//// * Day 3  — Hexagonal: Implements use cases, uses outbound ports. No direct JPA.
//// * Day 8  — Full CRUD orchestration.
//// * Day 9  — Business invariants enforced at service level.
//// * Day 20 — Metrics via MeterRegistry (separate metrics component).
//// */
////@Service
////@RequiredArgsConstructor
////@Slf4j
////@Transactional
////public class ProductService implements CreateProductUseCase, GetProductUseCase {
////
////    private final SaveProductPort savePort;
////    private final LoadProductPort loadPort;
////
////    // ───────────── CREATE ─────────────
////
////    @Override
////    public Product create(CreateProductCommand cmd) {
////        log.info("Creating product: name={}, price={}, categoryId={}",
////                 cmd.name(), cmd.price(), cmd.categoryId());
////
////        Product product = new Product(
////            null,
////            cmd.name().trim(),
////            cmd.price(),
////            ProductStatus.ACTIVE,
////            cmd.categoryId(),
////            cmd.supplierId(),
////            LocalDateTime.now(),
////            LocalDateTime.now()
////        );
////        Product saved = savePort.save(product);
////        log.info("Product created with id={}", saved.id());
////        return saved;
////    }
////
////    // ───────────── UPDATE ─────────────
////
////    @Override
////    public Product update(Long id, UpdateProductCommand cmd) {
////        log.info("Updating product id={}", id);
////
////        Product existing = loadPort.findById(id)
////            .orElseThrow(() -> new EntityNotFoundException(
////                "Product not found with id: " + id));
////
////        Product updated = new Product(
////            existing.id(),
////            cmd.name() != null ? cmd.name().trim() : existing.name(),
////            cmd.price() != null ? cmd.price() : existing.price(),
////            cmd.status() != null ? cmd.status() : existing.status(),
////            cmd.categoryId() != null ? cmd.categoryId() : existing.categoryId(),
////            cmd.supplierId() != null ? cmd.supplierId() : existing.supplierId(),
////            existing.createdAt(),
////            LocalDateTime.now()
////        );
////        return savePort.save(updated);
////    }
////
////    // ───────────── DELETE ─────────────
////
////    @Override
////    public void delete(Long id) {
////        log.info("Deleting product id={}", id);
////        if (!savePort.existsById(id)) {
////            throw new EntityNotFoundException("Product not found with id: " + id);
////        }
////        savePort.deleteById(id);
////    }
////
////    // ───────────── READ ─────────────
////
////    @Override
////    @Transactional(readOnly = true)
////    public Product getById(Long id) {
////        return loadPort.findById(id)
////            .orElseThrow(() -> new EntityNotFoundException(
////                "Product not found with id: " + id));
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public Page<Product> list(Pageable pageable) {
////        return loadPort.findAll(pageable);
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public Page<Product> findByStatus(ProductStatus status, Pageable pageable) {
////        return loadPort.findByStatus(status, pageable);
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public List<Product> findByCategoryId(Long categoryId) {
////        return loadPort.findByCategoryId(categoryId);
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public Page<Product> search(String query, Pageable pageable) {
////        return loadPort.search(query, pageable);
////    }
////
////
////
////    public List<Product> getProducts() {
////        log.info("Fetching products from database");
////        return productRepository.findAll();
////    }
////
////}
//
//package com.capgemini.training.systemapi.application.service;
//
//import com.capgemini.training.systemapi.application.port.in.CreateProductCommand;
//import com.capgemini.training.systemapi.application.port.in.CreateProductUseCase;
//import com.capgemini.training.systemapi.application.port.in.GetProductUseCase;
//import com.capgemini.training.systemapi.application.port.in.UpdateProductCommand;
//import com.capgemini.training.systemapi.application.port.out.LoadProductPort;
//import com.capgemini.training.systemapi.application.port.out.SaveProductPort;
//import com.capgemini.training.systemapi.config.DbRequestLogger;
//import com.capgemini.training.systemapi.domain.model.Product;
//import com.capgemini.training.systemapi.domain.model.ProductStatus;
//import jakarta.persistence.EntityNotFoundException;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//@Transactional
//public class ProductService
//        implements CreateProductUseCase, GetProductUseCase {
//
//    private final SaveProductPort savePort;
//    private final LoadProductPort loadPort;
//
//    // ───────────── CREATE ─────────────
//
//    @Override
//    public Product create(CreateProductCommand cmd) {
//        log.info("Creating product: name={}, price={}, categoryId={}",
//                cmd.name(), cmd.price(), cmd.categoryId());
//
//        Product product = new Product(
//                null,
//                cmd.name().trim(),
//                cmd.price(),
//                ProductStatus.ACTIVE,
//                cmd.categoryId(),
//                cmd.supplierId(),
//                LocalDateTime.now(),
//                LocalDateTime.now()
//        );
//
//        Product saved = savePort.save(product);
//        log.info("Product created with id={}", saved.id());
//        return saved;
//    }
//
//    // ───────────── UPDATE ─────────────
//
//    @Override
//    public Product update(Long id, UpdateProductCommand cmd) {
//        log.info("Updating product id={}", id);
//
//        Product existing = loadPort.findById(id)
//                .orElseThrow(() ->
//                        new EntityNotFoundException("Product not found with id: " + id));
//
//        Product updated = new Product(
//                existing.id(),
//                cmd.name() != null ? cmd.name().trim() : existing.name(),
//                cmd.price() != null ? cmd.price() : existing.price(),
//                cmd.status() != null ? cmd.status() : existing.status(),
//                cmd.categoryId() != null ? cmd.categoryId() : existing.categoryId(),
//                cmd.supplierId() != null ? cmd.supplierId() : existing.supplierId(),
//                existing.createdAt(),
//                LocalDateTime.now()
//        );
//
//        return savePort.save(updated);
//    }
//
//    // ───────────── DELETE ─────────────
//
//    @Override
//    public void delete(Long id) {
//        log.info("Deleting product id={}", id);
//
//        if (!savePort.existsById(id)) {
//            throw new EntityNotFoundException("Product not found with id: " + id);
//        }
//
//        savePort.deleteById(id);
//    }
//
//    // ───────────── READ ─────────────
//
//    @Override
//    @Transactional(readOnly = true)
//    public Product getById(Long id) {
//        return loadPort.findById(id)
//                .orElseThrow(() ->
//                        new EntityNotFoundException("Product not found with id: " + id));
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Page<Product> list(Pageable pageable) {
//        return loadPort.findAll(pageable);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Page<Product> findByStatus(ProductStatus status, Pageable pageable) {
//        return loadPort.findByStatus(status, pageable);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<Product> findByCategoryId(Long categoryId) {
//        return loadPort.findByCategoryId(categoryId);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Page<Product> search(String query, Pageable pageable) {
//        return loadPort.search(query, pageable);
//    }
//
//}

package com.capgemini.training.systemapi.application.service;

import com.capgemini.training.systemapi.application.port.in.CreateProductCommand;
import com.capgemini.training.systemapi.application.port.in.CreateProductUseCase;
import com.capgemini.training.systemapi.application.port.in.GetProductUseCase;
import com.capgemini.training.systemapi.application.port.in.UpdateProductCommand;
import com.capgemini.training.systemapi.application.port.out.LoadProductPort;
import com.capgemini.training.systemapi.application.port.out.SaveProductPort;
import com.capgemini.training.systemapi.config.DbRequestLogger;
import com.capgemini.training.systemapi.domain.model.Product;
import com.capgemini.training.systemapi.domain.model.ProductStatus;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService
        implements CreateProductUseCase, GetProductUseCase {

    private final SaveProductPort savePort;
    private final LoadProductPort loadPort;
    private final DbRequestLogger dbLogger;

    // ───────────── READ (THIS IS THE KEY METHOD) ─────────────

    @Override
    @Transactional(readOnly = true)
    public Page<Product> list(Pageable pageable) {

        // ✅ GUARANTEED DB WRITE WITH CORRELATION ID
        dbLogger.log(
                "system-api",
                "Listing products (page=" + pageable.getPageNumber() + ")"
        );

        return loadPort.findAll(pageable);
    }

    // ───────────── CREATE ─────────────

    @Override
    public Product create(CreateProductCommand cmd) {

        log.info("Creating product: name={}, price={}, categoryId={}",
                cmd.name(), cmd.price(), cmd.categoryId());

        Product product = new Product(
                null,
                cmd.name().trim(),
                cmd.price(),
                ProductStatus.ACTIVE,
                cmd.categoryId(),
                cmd.supplierId(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        Product saved = savePort.save(product);

        log.info("Product created with id={}", saved.id());

        return saved;
    }

    // ───────────── UPDATE ─────────────

    @Override
    public Product update(Long id, UpdateProductCommand cmd) {

        Product existing = loadPort.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Product not found with id: " + id));

        Product updated = new Product(
                existing.id(),
                cmd.name() != null ? cmd.name().trim() : existing.name(),
                cmd.price() != null ? cmd.price() : existing.price(),
                cmd.status() != null ? cmd.status() : existing.status(),
                cmd.categoryId() != null ? cmd.categoryId() : existing.categoryId(),
                cmd.supplierId() != null ? cmd.supplierId() : existing.supplierId(),
                existing.createdAt(),
                LocalDateTime.now()
        );

        return savePort.save(updated);
    }

    // ───────────── DELETE ─────────────

    @Override
    public void delete(Long id) {
        if (!savePort.existsById(id)) {
            throw new EntityNotFoundException("Product not found with id: " + id);
        }
        savePort.deleteById(id);
    }

    // ───────────── OTHER READS ─────────────

    @Override
    @Transactional(readOnly = true)
    public Product getById(Long id) {
        return loadPort.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Product not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> findByStatus(ProductStatus status, Pageable pageable) {
        return loadPort.findByStatus(status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByCategoryId(Long categoryId) {
        return loadPort.findByCategoryId(categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> search(String query, Pageable pageable) {
        return loadPort.search(query, pageable);
    }
}