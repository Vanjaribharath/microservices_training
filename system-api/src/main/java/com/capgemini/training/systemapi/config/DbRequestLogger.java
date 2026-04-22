package com.capgemini.training.systemapi.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DbRequestLogger {

    private final JdbcTemplate jdbcTemplate;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String serviceName, String message) {

        String correlationId = MDC.get("correlationId");

        try {
            jdbcTemplate.update(
                    """
                    INSERT INTO application_logs
                      (service_name, message, correlation_id, created_at)
                    VALUES (?, ?, ?, ?)
                    """,
                    serviceName,
                    message,
                    correlationId,
                    LocalDateTime.now()
            );
        } catch (Exception ex) {
            // 🚨 CRITICAL: logging must NEVER break the request
            log.error(
                    "FAILED TO WRITE LOG TO DB [correlationId={}]: {}",
                    correlationId,
                    ex.getMessage()
            );
        }
    }
}