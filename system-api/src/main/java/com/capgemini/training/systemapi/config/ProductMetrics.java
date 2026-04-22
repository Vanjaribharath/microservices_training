package com.capgemini.training.systemapi.config;

import io.micrometer.core.instrument.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Day 20 — Custom business metrics via Micrometer.
 * Counters: products_created_total, products_deleted_total.
 * Timer: product_request_duration (p50/p95/p99 percentiles).
 * Gauge: total products count.
 * Access Prometheus endpoint: GET /actuator/prometheus
 */
@Component
@RequiredArgsConstructor
public class ProductMetrics {

    private final MeterRegistry registry;

    private Counter productsCreated;
    private Counter productsDeleted;
    private Timer   requestDuration;

    @PostConstruct
    void init() {
        productsCreated = Counter.builder("products.created.total")
            .description("Total number of products created")
            .tag("service", "system-api")
            .register(registry);

        productsDeleted = Counter.builder("products.deleted.total")
            .description("Total number of products deleted")
            .tag("service", "system-api")
            .register(registry);

        requestDuration = Timer.builder("product.request.duration")
            .description("Product API request duration")
            .tag("service", "system-api")
            .publishPercentiles(0.50, 0.95, 0.99)
            .publishPercentileHistogram()
            .register(registry);
    }

    public void recordCreated()              { productsCreated.increment(); }
    public void recordDeleted()              { productsDeleted.increment(); }
    public Timer.Sample startTimer()         { return Timer.start(registry); }
    public void stopTimer(Timer.Sample s)    { s.stop(requestDuration); }
}
