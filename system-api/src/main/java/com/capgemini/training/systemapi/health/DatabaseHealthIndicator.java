package com.capgemini.training.systemapi.health;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Day 22 — Custom Health Indicator for database connectivity.
 * Checked on: GET /actuator/health/readiness
 * Cloud-native readiness: if DB is down, pod is NOT ready (stop routing traffic).
 */
@Component("database")
@RequiredArgsConstructor
public class DatabaseHealthIndicator implements HealthIndicator {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Health health() {
        try {
            Integer result = jdbcTemplate.queryForObject(
                "SELECT 1", Integer.class);

            return Health.up()
                .withDetail("status", "PostgreSQL reachable")
                .withDetail("ping", result)
                .withDetail("validation", "SELECT 1 returned " + result)
                .build();

        } catch (Exception ex) {
            return Health.down(ex)
                .withDetail("status", "PostgreSQL unreachable")
                .withDetail("error", ex.getMessage())
                .build();
        }
    }
}
