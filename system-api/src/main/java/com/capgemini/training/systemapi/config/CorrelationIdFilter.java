package com.capgemini.training.systemapi.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Day 12 — Correlation ID Filter.
 *
 * FIXED: Now logs an INFO entry at request start with the correlation_id
 * already in MDC. This guarantees at least one DB row per request
 * has a non-null correlation_id.
 *
 * How it works:
 * 1. Read X-Correlation-ID from incoming request header
 * 2. Generate UUID if not present
 * 3. Put into MDC (all subsequent log calls on this thread get it)
 * 4. Write X-Correlation-ID back into response header
 * 5. Log REQUEST START at INFO (written to DB with correlation_id populated)
 * 6. On exit: log REQUEST END with status code
 * 7. Clean up MDC (prevent thread pool leakage)
 */
@Component
@Order(1)
@Slf4j
public class CorrelationIdFilter implements Filter {

    public static final String CORRELATION_HEADER = "X-Correlation-ID";
    public static final String MDC_KEY            = "correlationId";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        // 1. Get or generate correlation ID
        String correlationId = request.getHeader(CORRELATION_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        // 2. Set in MDC — all log calls on this thread now have correlationId
        MDC.put(MDC_KEY, correlationId);

        // 3. Echo back in response header
        response.setHeader(CORRELATION_HEADER, correlationId);

        // 4. EXPLICIT INFO LOG — guarantees a DB row with this correlation_id
        //    This is the entry that will always appear in application_logs
        log.info("REQUEST  [{} {}] correlationId={}",
            request.getMethod(), request.getRequestURI(), correlationId);

        long start = System.currentTimeMillis();

        try {
            chain.doFilter(req, res);
        } finally {
            // 5. Log request completion with status
            long duration = System.currentTimeMillis() - start;
            log.info("RESPONSE [{} {}] status={} duration={}ms correlationId={}",
                request.getMethod(), request.getRequestURI(),
                response.getStatus(), duration, correlationId);

            // 6. CRITICAL: clean up MDC to avoid leaking into next request
            //    (Tomcat reuses threads from thread pool)
            MDC.remove(MDC_KEY);
        }
    }
}
