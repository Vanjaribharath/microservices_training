package com.capgemini.training.systemapi.config;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.core.AppenderBase;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Custom synchronous Logback Appender — writes structured log events to application_logs.
 *
 * FIXED: Made SYNCHRONOUS (was async before — async thread loses MDC context).
 * MDC is ThreadLocal. When the async appender dispatches to a worker thread,
 * MDC.get() on that thread returns null.
 *
 * ILoggingEvent.getMDCPropertyMap() DOES capture MDC at event creation time
 * (on the original thread). This is the correct approach and it works
 * even when the appender itself runs asynchronously — BUT only if you read
 * from event.getMDCPropertyMap(), not MDC.get() directly.
 *
 * The previous implementation used event.getMDCPropertyMap() correctly,
 * but this version also runs synchronously to be safe and simpler to debug.
 *
 * Fields persisted: timestamp, level, service_name, logger_name, message,
 *                   correlation_id, trace_id, span_id, thread_name, exception_detail
 */
public class DatabaseLogAppender extends AppenderBase<ILoggingEvent> {

    private static final int    BUFFER_MAX  = 500;
    private static volatile DataSource dataSource;
    // Buffer holds events that arrive before Spring sets the DataSource
    private static final List<ILoggingEvent> eventBuffer = new CopyOnWriteArrayList<>();

    private String serviceName = "system-api";

    /** Called by LogbackDataSourceBridge after Spring context fully starts. */
    public static void setDataSource(DataSource ds) {
        dataSource = ds;
        flushBuffer();  // Write all buffered startup events now
    }

    public void setServiceName(String name) { this.serviceName = name; }

    @Override
    protected void append(ILoggingEvent event) {
        // Freeze the MDC map into the event NOW (on the calling thread)
        // event.prepareForDeferredProcessing() ensures MDC is captured
        event.prepareForDeferredProcessing();

        if (dataSource == null) {
            if (eventBuffer.size() < BUFFER_MAX) {
                eventBuffer.add(event);
            }
            return;
        }
        writeToDb(event);
    }

    private static void flushBuffer() {
        List<ILoggingEvent> copy = new ArrayList<>(eventBuffer);
        eventBuffer.clear();
        copy.forEach(DatabaseLogAppender::writeToDb);
    }

    private static void writeToDb(ILoggingEvent event) {
        if (dataSource == null) return;

        String sql = """
            INSERT INTO application_logs
              (timestamp, level, service_name, logger_name, message,
               correlation_id, trace_id, span_id, thread_name, exception_detail)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection  conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // MDC values are read from the EVENT's captured MDC map
            // (NOT from MDC.get() — which would be empty on wrong thread)
            var mdc = event.getMDCPropertyMap();

            ps.setTimestamp(1, Timestamp.from(Instant.ofEpochMilli(event.getTimeStamp())));
            ps.setString(2, event.getLevel().toString());
            ps.setString(3, "system-api");
            ps.setString(4, cap(event.getLoggerName(), 200));
            ps.setString(5, cap(event.getFormattedMessage(), 2000));
            ps.setString(6, mdc.getOrDefault("correlationId", null));   // ← KEY FIX
            ps.setString(7, mdc.getOrDefault("traceId", null));
            ps.setString(8, mdc.getOrDefault("spanId", null));
            ps.setString(9, cap(event.getThreadName(), 100));
            ps.setString(10, extractEx(event.getThrowableProxy()));

            ps.executeUpdate();

        }
        catch (Exception ex) {
            ex.printStackTrace();   // SHOW THE REAL SQL ERROR
        }
//        } catch (Exception ex) {
//            System.err.println("[DatabaseLogAppender] Write failed: " + ex.getMessage());
//        }
    }

    private static String extractEx(IThrowableProxy p) {
        if (p == null) return null;
        var sb = new StringBuilder(p.getClassName()).append(": ").append(p.getMessage());
        if (p.getStackTraceElementProxyArray() != null &&
            p.getStackTraceElementProxyArray().length > 0) {
            sb.append("\n\tat ").append(
                p.getStackTraceElementProxyArray()[0].getSTEAsString());
        }
        return cap(sb.toString(), 1000);
    }

    private static String cap(String s, int max) {
        if (s == null) return null;
        return s.length() > max ? s.substring(0, max - 3) + "..." : s;
    }
}
