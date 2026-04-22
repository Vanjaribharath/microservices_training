package com.capgemini.training.systemapi.health;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Day 22 — Verifies that the products table exists and is accessible.
 * More granular check than just pinging the DB.
 */
@Component("productTable")
@RequiredArgsConstructor
public class ProductTableHealthIndicator implements HealthIndicator {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Health health() {
        try {
            Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM products", Long.class);

            return Health.up()
                .withDetail("table", "products")
                .withDetail("rowCount", count)
                .build();

        } catch (Exception ex) {
            return Health.down(ex)
                .withDetail("table", "products")
                .withDetail("error", ex.getMessage())
                .build();
        }
    }
}
