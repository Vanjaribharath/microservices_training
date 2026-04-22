package com.capgemini.training.systemapi.service;

import com.capgemini.training.systemapi.application.port.in.CreateProductCommand;
import com.capgemini.training.systemapi.application.port.out.LoadProductPort;
import com.capgemini.training.systemapi.application.port.out.SaveProductPort;
import com.capgemini.training.systemapi.application.service.ProductService;
import com.capgemini.training.systemapi.domain.model.Product;
import com.capgemini.training.systemapi.domain.model.ProductStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Day 10 — Unit tests for ProductService using Mockito.
 * No Spring context needed — pure unit tests. Fast execution.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock SaveProductPort savePort;
    @Mock LoadProductPort loadPort;
    @InjectMocks ProductService service;

    @Test
    void create_shouldSaveProductWithActiveStatus() {
        // Given
        var cmd = new CreateProductCommand("Premium Widget", new BigDecimal("29.99"), 1L, null);
        var expected = new Product(1L, "Premium Widget", new BigDecimal("29.99"),
            ProductStatus.ACTIVE, 1L, null, LocalDateTime.now(), LocalDateTime.now());

        when(savePort.save(any(Product.class))).thenReturn(expected);

        // When
        Product result = service.create(cmd);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Premium Widget");
        assertThat(result.status()).isEqualTo(ProductStatus.ACTIVE);
        verify(savePort).save(any(Product.class));
    }

    @Test
    void create_shouldTrimProductName() {
        var cmd = new CreateProductCommand("  Widget  ", new BigDecimal("9.99"), 1L, null);
        var expected = new Product(1L, "Widget", new BigDecimal("9.99"),
            ProductStatus.ACTIVE, 1L, null, LocalDateTime.now(), LocalDateTime.now());

        when(savePort.save(any(Product.class))).thenReturn(expected);

        Product result = service.create(cmd);
        assertThat(result.name()).isEqualTo("Widget");
    }

    @Test
    void domain_shouldRejectNegativePrice() {
        assertThatThrownBy(() ->
            new Product(null, "Bad Product", new BigDecimal("-1.00"),
                ProductStatus.ACTIVE, 1L, null, null, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("cannot be negative");
    }

    @Test
    void delete_shouldThrowWhenProductNotFound() {
        when(savePort.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
            .isInstanceOf(jakarta.persistence.EntityNotFoundException.class)
            .hasMessageContaining("999");
    }
}
