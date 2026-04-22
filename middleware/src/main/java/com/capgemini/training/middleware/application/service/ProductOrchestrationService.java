package com.capgemini.training.middleware.application.service;

import com.capgemini.training.middleware.adapter.out.feign.SystemApiClient;
import com.capgemini.training.middleware.adapter.out.feign.dto.ProductDTO;
import com.capgemini.training.middleware.application.port.in.GetEnrichedProductUseCase;
import com.capgemini.training.middleware.domain.model.EnrichedProduct;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Day 11 — Calls system-api via Feign to get raw product.
 * Day 12 — Applies middleware business logic (tax, display label, price format).
 * Day 13 — @CircuitBreaker + @Retry + @Bulkhead for fault tolerance.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductOrchestrationService implements GetEnrichedProductUseCase {

    private final SystemApiClient systemApiClient;
    private static final BigDecimal TAX_RATE = new BigDecimal("0.18"); // 18% GST

    // Day 13 — All three patterns stacked: CircuitBreaker → Retry → Bulkhead
    @Override
    @CircuitBreaker(name = "systemApi", fallbackMethod = "getEnrichedFallback")
    @Retry(name = "systemApi")
    @Bulkhead(name = "systemApi")
    public EnrichedProduct getEnriched(Long id) {
        log.debug("Fetching enriched product id={}", id);

        ProductDTO raw = systemApiClient.getProductById(id);

        BigDecimal taxAmount = raw.price()
            .multiply(TAX_RATE)
            .setScale(2, RoundingMode.HALF_UP);

        String displayLabel = buildDisplayLabel(raw);
        String formattedPrice = formatCurrency(raw.price());

        log.debug("Product id={} enriched: tax={}, label={}", id, taxAmount, displayLabel);
        return new EnrichedProduct(raw, taxAmount, displayLabel, formattedPrice);
    }

    // Day 13 — Fallback method — same signature + Throwable parameter
    private EnrichedProduct getEnrichedFallback(Long id, Throwable t) {
        log.warn("Circuit open or error for product id={}: {}", id, t.getMessage());

        ProductDTO placeholder = new ProductDTO(
            id, "Unavailable", BigDecimal.ZERO, "UNKNOWN",
            null, null, null, null);

        return new EnrichedProduct(
            placeholder, BigDecimal.ZERO,
            "[UNAVAILABLE]", "₹0.00");
    }

    private String buildDisplayLabel(ProductDTO product) {
        return "[" + product.status() + "] " + product.name().toUpperCase();
    }

    private String formatCurrency(BigDecimal price) {
        return "₹" + String.format("%.2f", price);
    }
}
