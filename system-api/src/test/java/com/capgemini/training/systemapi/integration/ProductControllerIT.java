package com.capgemini.training.systemapi.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Day 10 — Full integration test with a real PostgreSQL via Testcontainers.
 * Tests the complete HTTP → Controller → Service → JPA → DB cycle.
 * No mocks — this is the real deal.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
class ProductControllerIT {

    // Day 10 — Real PostgreSQL 16 in Docker (for tests only)
    @Container
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",      postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled",      () -> "true");
    }

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
    }

    @Test
    void createAndGetCategory_shouldReturn201Then200() {
        // Create category first (required for product)
        var catBody = Map.of("name", "TestCategory", "description", "Integration test category");
        ResponseEntity<Map> catResponse = restTemplate.postForEntity(
            baseUrl + "/api/v1/categories", catBody, Map.class);

        assertThat(catResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(catResponse.getBody()).containsKey("id");

        Long categoryId = ((Number) catResponse.getBody().get("id")).longValue();

        // Create product
        var productBody = Map.of(
            "name", "Integration Test Widget",
            "price", 99.99,
            "categoryId", categoryId
        );
        ResponseEntity<Map> createResp = restTemplate.postForEntity(
            baseUrl + "/api/v1/products", productBody, Map.class);

        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResp.getHeaders().getLocation()).isNotNull();

        Long productId = ((Number) createResp.getBody().get("id")).longValue();

        // GET the product back
        ResponseEntity<Map> getResp = restTemplate.getForEntity(
            baseUrl + "/api/v1/products/" + productId, Map.class);

        assertThat(getResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResp.getBody().get("name")).isEqualTo("Integration Test Widget");
        assertThat(getResp.getBody().get("status")).isEqualTo("ACTIVE");
    }

    @Test
    void createProduct_shouldReturn400ForBlankName() {
        var body = Map.of("name", "", "price", 9.99, "categoryId", 1);
        ResponseEntity<Map> response = restTemplate.postForEntity(
            baseUrl + "/api/v1/products", body, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsKey("errors");
    }

    @Test
    void createProduct_shouldReturn400ForNegativePrice() {
        var body = Map.of("name", "BadProduct", "price", -1.0, "categoryId", 1);
        ResponseEntity<Map> response = restTemplate.postForEntity(
            baseUrl + "/api/v1/products", body, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getProduct_shouldReturn404ForNonexistentId() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
            baseUrl + "/api/v1/products/99999", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().get("title")).isEqualTo("Resource Not Found");
    }

    @Test
    void listProducts_shouldReturnPageWithMetadata() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
            baseUrl + "/api/v1/products?page=0&size=10", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsKey("content");
        assertThat(response.getBody()).containsKey("totalElements");
        assertThat(response.getBody()).containsKey("totalPages");
    }

    @Test
    void correlationId_shouldBePropagatedInResponse() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Correlation-ID", "integration-test-corr-id");
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
            baseUrl + "/api/v1/products", HttpMethod.GET, request, Map.class);

        assertThat(response.getHeaders().getFirst("X-Correlation-ID"))
            .isEqualTo("integration-test-corr-id");
    }

    @Test
    void healthEndpoints_shouldBeAccessible() {
        // Day 22 — Liveness probe
        ResponseEntity<Map> liveness = restTemplate.getForEntity(
            baseUrl + "/actuator/health/liveness", Map.class);
        assertThat(liveness.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(liveness.getBody().get("status")).isEqualTo("UP");

        // Day 22 — Full health
        ResponseEntity<Map> fullHealth = restTemplate.getForEntity(
            baseUrl + "/actuator/health", Map.class);
        assertThat(fullHealth.getStatusCode()).isIn(HttpStatus.OK, HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(fullHealth.getBody()).containsKey("components");
    }

    @Test
    void prometheusEndpoint_shouldReturnMetrics() {
        ResponseEntity<String> response = restTemplate.getForEntity(
            baseUrl + "/actuator/prometheus", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("jvm_memory");
        assertThat(response.getBody()).contains("http_server_requests");
    }
}
