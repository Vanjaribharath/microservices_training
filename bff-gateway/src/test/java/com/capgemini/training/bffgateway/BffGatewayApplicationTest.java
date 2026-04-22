package com.capgemini.training.bffgateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Day 10 — Spring context loads successfully (smoke test).
 * Verifies: all beans wire correctly, no configuration errors.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class BffGatewayApplicationTest {

    @Test
    void contextLoads() {
        // Spring context loads without errors = test passes
    }
}
