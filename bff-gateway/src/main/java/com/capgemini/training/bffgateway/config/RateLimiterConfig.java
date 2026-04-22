package com.capgemini.training.bffgateway.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * Day 18 — Rate Limiting using Redis token bucket.
 * @ConditionalOnProperty: only active when redis.rate-limiter.enabled=true
 * If Redis is not available, this entire config is SKIPPED gracefully.
 *
 * Default: 10 requests/second per IP, burst capacity 20.
 */
@Configuration
@ConditionalOnProperty(
    prefix = "redis.rate-limiter",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = false  // Disabled by default in local profile
)
public class RateLimiterConfig {

    /**
     * Token bucket: replenishRate = sustained RPS, burstCapacity = spike allowance.
     * Day 18 — Protect all downstream services from abuse at the edge.
     */
    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(
            10,  // replenishRate: 10 requests/second
            20,  // burstCapacity: allow burst up to 20
            1    // requestedTokens: each request costs 1 token
        );
    }

    /**
     * Key resolver: rate limit per IP address (X-Forwarded-For or remote address).
     * Day 18 — Per-client rate limiting.
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String forwarded = exchange.getRequest().getHeaders()
                .getFirst("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return Mono.just(forwarded.split(",")[0].trim());
            }
            return Mono.justOrEmpty(
                exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getHostString()
                    : "unknown");
        };
    }
}
