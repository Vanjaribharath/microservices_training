package com.capgemini.training.middleware.config;

import feign.FeignException;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/**
 * Day 14 — Global exception handler for Middleware with RFC 7807 ProblemDetail.
 *
 * FIXED: Added IllegalArgumentException handler (for validation errors
 * thrown manually in ProductController before calling Feign).
 *
 * Error translation map:
 * - IllegalArgumentException          → 400 Bad Request
 * - EntityNotFoundException           → 404 Not Found
 * - FeignException(404)               → 404 Not Found
 * - FeignException(400)               → 400 Bad Request
 * - FeignException(5xx)               → 502 Bad Gateway
 * - CallNotPermittedException         → 503 Service Unavailable
 * - BulkheadFullException             → 429 Too Many Requests
 * - Exception (fallback)              → 500 Internal Server Error
 */
@RestControllerAdvice
@Slf4j
public class MiddlewareExceptionHandler {

    // ─── Validation / Domain errors ──────────────────────────
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArg(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setType(URI.create("/errors/invalid-argument"));
        pd.setTitle("Invalid Request");
        pd.setDetail(ex.getMessage());
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.warn("Validation error in middleware: {}", ex.getMessage());
        return pd;
    }

    // ─── Feign downstream errors ──────────────────────────────
    @ExceptionHandler(FeignException.class)
    public ProblemDetail handleFeignException(FeignException ex) {
        int mapped = switch (ex.status()) {
            case 400 -> 400;
            case 404 -> 404;
            case 422 -> 422;
            default  -> 502;  // All 5xx from system-api = 502 Bad Gateway
        };
        ProblemDetail pd = ProblemDetail.forStatus(mapped);
        pd.setType(URI.create("/errors/downstream-error"));
        pd.setTitle(mapped == 502 ? "Downstream Service Error" : "System API Error");
        pd.setDetail("System API call failed: HTTP " + ex.status());
        pd.setProperty("correlationId",    MDC.get("correlationId"));
        pd.setProperty("downstreamStatus", ex.status());
        log.error("Feign error from system-api (status={}): {}", ex.status(), ex.getMessage());
        return pd;
    }

    // ─── Circuit Breaker OPEN ─────────────────────────────────
    @ExceptionHandler(CallNotPermittedException.class)
    public ProblemDetail handleCircuitOpen(CallNotPermittedException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(503);
        pd.setType(URI.create("/errors/circuit-open"));
        pd.setTitle("Service Temporarily Unavailable");
        pd.setDetail("System API is not responding. Circuit OPEN for: " +
                     ex.getCausingCircuitBreakerName() + ". Retry in 30 seconds.");
        pd.setProperty("correlationId",  MDC.get("correlationId"));
        pd.setProperty("circuitBreaker", ex.getCausingCircuitBreakerName());
        log.warn("Circuit breaker OPEN: {}", ex.getCausingCircuitBreakerName());
        return pd;
    }

    // ─── Bulkhead Full ────────────────────────────────────────
    @ExceptionHandler(BulkheadFullException.class)
    public ProblemDetail handleBulkheadFull(BulkheadFullException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(429);
        pd.setType(URI.create("/errors/too-many-requests"));
        pd.setTitle("Too Many Concurrent Requests");
        pd.setDetail("Bulkhead capacity reached: " + ex.getMessage());
        pd.setProperty("correlationId", MDC.get("correlationId"));
        return pd;
    }

    // ─── Not Found ────────────────────────────────────────────
    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(404);
        pd.setType(URI.create("/errors/not-found"));
        pd.setTitle("Resource Not Found");
        pd.setDetail(ex.getMessage());
        pd.setProperty("correlationId", MDC.get("correlationId"));
        return pd;
    }

    // ─── Generic fallback ─────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        ProblemDetail pd = ProblemDetail.forStatus(500);
        pd.setType(URI.create("/errors/internal"));
        pd.setTitle("Internal Server Error");
        pd.setDetail("Unexpected error in middleware");
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.error("Unhandled exception in middleware [correlationId={}]",
                  MDC.get("correlationId"), ex);
        return pd;
    }
}
