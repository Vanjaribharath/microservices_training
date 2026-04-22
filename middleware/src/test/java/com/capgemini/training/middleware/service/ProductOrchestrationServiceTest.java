package com.capgemini.training.middleware.service;

import com.capgemini.training.middleware.adapter.out.feign.SystemApiClient;
import com.capgemini.training.middleware.adapter.out.feign.dto.ProductDTO;
import com.capgemini.training.middleware.application.service.ProductOrchestrationService;
import com.capgemini.training.middleware.domain.model.EnrichedProduct;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Day 14 — Unit tests for ProductOrchestrationService.
 * Mocks the Feign client — no system-api running needed.
 * Tests: happy path, enrichment logic, fallback behavior.
 */
@ExtendWith(MockitoExtension.class)
class ProductOrchestrationServiceTest {

    @Mock
    SystemApiClient systemApiClient;

    @InjectMocks
    ProductOrchestrationService service;

    @Test
    void getEnriched_shouldCalculateTaxAt18Percent() {
        // Given — product with price 100.00
        ProductDTO dto = new ProductDTO(
            1L, "Test Widget", new BigDecimal("100.00"),
            "ACTIVE", 1L, null, null, null);

        when(systemApiClient.getProductById(1L)).thenReturn(dto);

        // When
        EnrichedProduct result = service.getEnriched(1L);

        // Then — 18% GST on 100.00 = 18.00
        assertThat(result.product().id()).isEqualTo(1L);
        assertThat(result.taxAmount()).isEqualByComparingTo(new BigDecimal("18.00"));
        assertThat(result.formattedPrice()).contains("100.00");
        assertThat(result.displayLabel()).contains("ACTIVE");
        assertThat(result.displayLabel()).contains("TEST WIDGET");
        verify(systemApiClient).getProductById(1L);
    }

    @Test
    void getEnriched_shouldBuildDisplayLabelCorrectly() {
        ProductDTO dto = new ProductDTO(
            2L, "Smart Watch", new BigDecimal("2999.99"),
            "ACTIVE", 1L, null, null, null);

        when(systemApiClient.getProductById(2L)).thenReturn(dto);

        EnrichedProduct result = service.getEnriched(2L);

        assertThat(result.displayLabel()).isEqualTo("[ACTIVE] SMART WATCH");
    }

    @Test
    void getEnriched_shouldCalculateTaxWithRounding() {
        // 10.99 * 18% = 1.9782 → rounded to 1.98
        ProductDTO dto = new ProductDTO(
            3L, "Budget Item", new BigDecimal("10.99"),
            "ACTIVE", 1L, null, null, null);

        when(systemApiClient.getProductById(3L)).thenReturn(dto);

        EnrichedProduct result = service.getEnriched(3L);

        assertThat(result.taxAmount()).isEqualByComparingTo(new BigDecimal("1.98"));
    }

    @Test
    void getEnriched_shouldThrowWhenProductNotFound() {
        when(systemApiClient.getProductById(999L))
            .thenThrow(new EntityNotFoundException("Product not found with id: 999"));

        assertThatThrownBy(() -> service.getEnriched(999L))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("999");
    }
}
