package com.capgemini.training.bffgateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Day 16 — Custom GlobalFilter: logs every request with method, path, duration.
 * Adds X-Response-Time header to every response.
 * Day 19 — Structured logging with correlation ID.
 */
@Component
@Slf4j
public class RequestTimingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();
        String method = request.getMethod().name();
        String path   = request.getPath().value();
        String corrId = request.getHeaders().getFirst("X-Correlation-ID");

        log.info("Gateway → {} {} [correlationId={}]", method, path, corrId);

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long durationMs = System.currentTimeMillis() - startTime;
            int statusCode  = exchange.getResponse().getStatusCode() != null
                ? exchange.getResponse().getStatusCode().value() : 0;

            exchange.getResponse().getHeaders()
                .add("X-Response-Time", durationMs + "ms");

            log.info("Gateway ← {} {} | status={} | duration={}ms | correlationId={}",
                     method, path, statusCode, durationMs, corrId);
        }));
    }

    @Override
    public int getOrder() { return -1; }   // Run before all other filters
}
