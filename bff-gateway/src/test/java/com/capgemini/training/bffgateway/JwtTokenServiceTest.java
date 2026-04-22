package com.capgemini.training.bffgateway;

import com.capgemini.training.bffgateway.config.JwtTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Day 17 — Integration test for JWT token generation endpoint.
 * POST /auth/token → token returned → can be decoded.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class JwtTokenServiceTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @Test
    void generateToken_shouldReturnJwtForUser() {
        var request = new JwtTokenService.TokenRequest("john", "USER");

        ResponseEntity<Map> response = restTemplate.postForEntity(
            "http://localhost:" + port + "/auth/token",
            request, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsKey("token");
        assertThat(response.getBody()).containsKey("tokenType");
        assertThat(response.getBody()).containsKey("expiresIn");

        String token = (String) response.getBody().get("token");
        assertThat(token).startsWith("ey");   // JWT starts with base64 header
        assertThat(token.split("\\.")).hasSize(3);  // header.payload.signature
    }

    @Test
    void generateToken_shouldReturnTokenForAdmin() {
        var request = new JwtTokenService.TokenRequest("admin", "ADMIN");

        ResponseEntity<Map> response = restTemplate.postForEntity(
            "http://localhost:" + port + "/auth/token",
            request, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().get("role")).isEqualTo("ADMIN");
    }

    @Test
    void protectedEndpoint_shouldReturn401WithoutToken() {
        ResponseEntity<String> response = restTemplate.getForEntity(
            "http://localhost:" + port + "/api/v1/catalog/overview", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
