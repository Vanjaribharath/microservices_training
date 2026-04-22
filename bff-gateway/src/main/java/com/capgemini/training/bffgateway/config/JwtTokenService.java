package com.capgemini.training.bffgateway.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Day 17 — JWT token generator for LOCAL DEVELOPMENT testing.
 * POST /auth/token to get a JWT token.
 * In production: use a proper IdP (Keycloak, Auth0, etc.)
 *
 * Usage:
 * POST /auth/token
 * Body: {"username":"admin","role":"ADMIN"} or {"username":"user","role":"USER"}
 * Returns: {"token":"eyJhbGci...","expiresIn":3600}
 */
@Service
@RestController
@RequestMapping("/auth")
@Slf4j
public class JwtTokenService {

    @Value("${jwt.secret:capgemini-training-secret-key-minimum-256-bits-required}")
    private String jwtSecret;

    @Value("${jwt.expiration-seconds:3600}")
    private long expirationSeconds;

    @PostMapping("/token")
    public Mono<Map<String, Object>> generateToken(@RequestBody TokenRequest request) {
        log.info("Generating token for user={}, role={}", request.username(), request.role());

        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, Math.min(keyBytes.length, 32));
            keyBytes = padded;
        }
        SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");

        long now = System.currentTimeMillis();
        String token = Jwts.builder()
            .subject(request.username())
            .claim("roles", List.of(request.role()))    // SecurityConfig reads "roles" claim
            .issuedAt(new Date(now))
            .expiration(new Date(now + expirationSeconds * 1000))
            .signWith(secretKey, Jwts.SIG.HS256)
            .compact();

        return Mono.just(Map.of(
            "token", token,
            "tokenType", "Bearer",
            "expiresIn", expirationSeconds,
            "username", request.username(),
            "role", request.role()
        ));
    }

    public record TokenRequest(String username, String role) {}
}
