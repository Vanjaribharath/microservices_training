package com.capgemini.training.middleware.adapter.out.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Day 12 — Feign RequestInterceptor propagates X-Correlation-ID to system-api.
 * Every downstream Feign call carries the same correlation ID for traceability.
 * Day 19 — traceId also propagated automatically by Micrometer Tracing.
 */
@Component
public class CorrelationIdInterceptor implements RequestInterceptor {

    public static final String CORRELATION_HEADER = "X-Correlation-ID";

    @Override
    public void apply(RequestTemplate template) {
        String correlationId = MDC.get("correlationId");
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
            MDC.put("correlationId", correlationId);
        }
        template.header(CORRELATION_HEADER, correlationId);
    }
}
