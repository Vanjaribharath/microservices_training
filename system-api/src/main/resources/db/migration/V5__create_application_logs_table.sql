-- DB Logging requirement — Application logs table with correlation_id
-- Used by DatabaseLogAppender (Logback custom appender)
-- Stores structured log entries: timestamp, level, service, message, correlation_id

CREATE TABLE application_logs (
    id               BIGSERIAL       PRIMARY KEY,
    timestamp        TIMESTAMP       NOT NULL DEFAULT NOW(),
    level            VARCHAR(10)     NOT NULL,
    service_name     VARCHAR(100)    NOT NULL,
    logger_name      VARCHAR(200),
    message          TEXT            NOT NULL,
    correlation_id   VARCHAR(64),
    trace_id         VARCHAR(64),
    span_id          VARCHAR(64),
    thread_name      VARCHAR(100),
    exception_detail TEXT,
    created_at       TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Index for quick lookup by correlation_id (trace a request across services)
CREATE INDEX idx_logs_correlation_id ON application_logs(correlation_id);
-- Index for time-range queries (last N minutes of logs)
CREATE INDEX idx_logs_timestamp ON application_logs(timestamp DESC);
-- Index for filtering by level (ERROR, WARN, INFO)
CREATE INDEX idx_logs_level ON application_logs(level);
-- Index for service-specific filtering
CREATE INDEX idx_logs_service ON application_logs(service_name);

COMMENT ON TABLE application_logs IS 'Structured application logs with correlation tracking';
COMMENT ON COLUMN application_logs.correlation_id IS 'X-Correlation-ID header value for request tracing';
COMMENT ON COLUMN application_logs.trace_id       IS 'OpenTelemetry W3C trace ID (Day 21)';
COMMENT ON COLUMN application_logs.span_id        IS 'OpenTelemetry span ID (Day 21)';
