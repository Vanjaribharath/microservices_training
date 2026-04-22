package com.capgemini.training.middleware.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.*;

/**
 * Day 14 — Integration test using WireMock to stub system-api.
 * Tests: normal response, circuit breaker trigger, fallback response.
 * WireMock simulates system-api — no actual system-api required.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MiddlewareCircuitBreakerIT {

    static WireMockServer wireMockServer;

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        wireMockServer = new WireMockServer(
            WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMockServer.start();
        WireMock.configureFor(wireMockServer.port());
        registry.add("system-api.url", () -> "http://localhost:" + wireMockServer.port());
    }

    @AfterAll
    static void stopWireMock() {
        if (wireMockServer != null) wireMockServer.stop();
    }

    @BeforeEach
    void resetWireMock() {
        wireMockServer.resetAll();
    }

    @Test
    void catalogOverview_shouldReturn200WhenSystemApiUp() {
        // Stub system-api — products endpoint
        wireMockServer.stubFor(get(urlPathMatching("/api/v1/products.*"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                    {
                      "content": [
                        {"id":1,"name":"Widget","price":29.99,"status":"ACTIVE",
                         "categoryId":1,"supplierId":null,"createdAt":null,"updatedAt":null}
                      ],
                      "totalPages":1,"totalElements":1,"number":0,"size":20
                    }
                    """)));

        // Stub system-api — categories endpoint
        wireMockServer.stubFor(get(urlEqualTo("/api/v1/categories"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                    [{"id":1,"name":"Electronics","description":"Gadgets",
                      "createdAt":null,"updatedAt":null}]
                    """)));

        ResponseEntity<String> response = restTemplate.getForEntity(
            "http://localhost:" + port + "/api/v1/catalog/overview", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("featuredProducts");
        assertThat(response.getBody()).contains("categoryCount");
    }

    @Test
    void enrichedProduct_shouldReturnFallbackWhenSystemApiDown() {
        // Stub system-api to return 500 for product endpoint
        wireMockServer.stubFor(get(urlPathMatching("/api/v1/products/.*"))
            .willReturn(aResponse().withStatus(500)));

        // Make enough calls to trip the circuit breaker
        for (int i = 0; i < 7; i++) {
            restTemplate.getForEntity(
                "http://localhost:" + port + "/api/v1/catalog/products/1",
                String.class);
        }

        // After circuit opens, response should still be 200 (fallback kicks in)
        ResponseEntity<String> response = restTemplate.getForEntity(
            "http://localhost:" + port + "/api/v1/catalog/products/1", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UNAVAILABLE");
    }

    @Test
    void correlationId_shouldBePresentInResponse() {
        wireMockServer.stubFor(get(urlEqualTo("/api/v1/categories"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("[]")));

        wireMockServer.stubFor(get(urlPathMatching("/api/v1/products.*"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"content\":[],\"totalPages\":0,\"totalElements\":0,\"number\":0,\"size\":20}")));

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Correlation-ID", "test-correlation-id-abc-123");
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/catalog/overview",
            HttpMethod.GET, request, String.class);

        assertThat(response.getHeaders().getFirst("X-Correlation-ID"))
            .isEqualTo("test-correlation-id-abc-123");
    }
}
