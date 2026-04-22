package com.capgemini.training.middleware.health;

import com.capgemini.training.middleware.adapter.out.feign.SystemApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Day 22 — Custom HealthIndicator for system-api connectivity.
 * Exposed at: GET /actuator/health/readiness
 * If system-api is down: readiness probe fails → BFF stops routing to this middleware instance.
 */
@Component("systemApi")
@RequiredArgsConstructor
@Slf4j
public class SystemApiHealthIndicator implements HealthIndicator {

    private final SystemApiClient systemApiClient;

    @Override
    public Health health() {
        try {
            // Lightweight call to verify system-api is reachable
            systemApiClient.getCategories();
            return Health.up()
                .withDetail("service", "system-api")
                .withDetail("status", "reachable")
                .build();
        } catch (Exception ex) {
            log.warn("system-api health check failed: {}", ex.getMessage());
            return Health.down(ex)
                .withDetail("service", "system-api")
                .withDetail("status", "unreachable")
                .withDetail("error", ex.getMessage())
                .build();
        }
    }
}
