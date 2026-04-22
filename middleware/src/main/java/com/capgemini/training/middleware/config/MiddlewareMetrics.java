package com.capgemini.training.middleware.config;

import io.micrometer.core.instrument.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Day 20 — Custom Prometheus metrics for middleware.
 * Counters: catalog_requests_total, enrichment_fallbacks_total.
 * Timer: enrichment_duration.
 */
@Component
@RequiredArgsConstructor
public class MiddlewareMetrics {

    private final MeterRegistry registry;

    private Counter catalogRequests;
    private Counter enrichmentFallbacks;
    private Timer   enrichmentDuration;

    @PostConstruct
    void init() {
        catalogRequests = Counter.builder("catalog.requests.total")
            .description("Total catalog overview requests")
            .tag("service", "middleware")
            .register(registry);

        enrichmentFallbacks = Counter.builder("enrichment.fallbacks.total")
            .description("Number of times enrichment fallback was triggered")
            .tag("service", "middleware")
            .register(registry);

        enrichmentDuration = Timer.builder("enrichment.duration")
            .description("Product enrichment duration")
            .publishPercentiles(0.50, 0.95, 0.99)
            .register(registry);
    }

    public void recordCatalogRequest()     { catalogRequests.increment(); }
    public void recordEnrichmentFallback() { enrichmentFallbacks.increment(); }
    public Timer.Sample startTimer()       { return Timer.start(registry); }
    public void stopTimer(Timer.Sample s)  { s.stop(enrichmentDuration); }
}
