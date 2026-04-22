package com.capgemini.training.bffgateway.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.ReactiveHealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Day 22 — Reactive HealthIndicator for middleware connectivity.
 * Gateway's readiness probe checks middleware health.
 * If middleware is down, BFF reports NOT READY → traffic is NOT sent to this instance.
 */
@Component("middleware")
@RequiredArgsConstructor
@Slf4j
public class MiddlewareHealthIndicator implements ReactiveHealthIndicator {

    private final WebClient.Builder webClientBuilder;

    @Value("${middleware.url:http://localhost:8082}")
    private String middlewareUrl;

    @Override
    public Mono<Health> health() {
        WebClient client = webClientBuilder.baseUrl(middlewareUrl).build();

        return client.get()
            .uri("/actuator/health/liveness")
            .retrieve()
            .toBodilessEntity()
            .map(response -> Health.up()
                .withDetail("service", "middleware")
                .withDetail("url", middlewareUrl)
                .withDetail("status", "reachable")
                .build())
                .onErrorResume(ex -> {
                    Exception exception = (ex instanceof Exception)
                            ? (Exception) ex
                            : new Exception(ex);

                    log.warn("Middleware health check failed: {}", ex.getMessage());

                    return Mono.just(
                            Health.down(exception)
                                    .withDetail("service", "middleware")
                                    .withDetail("url", middlewareUrl)
                                    .withDetail("error", ex.getMessage())
                                    .build()
                    );
                });
//            .onErrorResume(ex -> {
//                log.warn("Middleware health check failed: {}", ex.getMessage());
//                return Mono.just(Health.down(ex)
//                    .withDetail("service", "middleware")
//                    .withDetail("url", middlewareUrl)
//                    .withDetail("error", ex.getMessage())
//                    .build());
//            });
    }
}

