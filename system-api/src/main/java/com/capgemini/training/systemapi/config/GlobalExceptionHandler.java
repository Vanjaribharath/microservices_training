package com.capgemini.training.systemapi.config;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Day 9  — Global exception handler with RFC 7807 ProblemDetail.
 * FIXED  — Added DataAccessException, HttpMessageNotReadableException handlers.
 * FIXED  — InvalidDataAccessApiUsageException (thrown by findById(null)) → 400.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ─── Bean Validation Errors (Day 9) ──────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setType(URI.create("/errors/validation"));
        pd.setTitle("Validation Failed");

        List<Map<String, String>> errors = ex.getFieldErrors().stream()
            .map(e -> Map.of(
                "field",   e.getField(),
                "message", e.getDefaultMessage() != null ? e.getDefaultMessage() : "Invalid value"))
            .toList();

        pd.setProperty("errors", errors);
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.warn("Validation failed: {} field(s)", errors.size());
        return pd;
    }

    // ─── Entity Not Found (Day 9) ─────────────────────────────
    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(404);
        pd.setType(URI.create("/errors/not-found"));
        pd.setTitle("Resource Not Found");
        pd.setDetail(ex.getMessage());
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.warn("Entity not found: {}", ex.getMessage());
        return pd;
    }

    // ─── Domain Invariant Violations ─────────────────────────
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArg(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setType(URI.create("/errors/invalid-argument"));
        pd.setTitle("Invalid Argument");
        pd.setDetail(ex.getMessage());
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.warn("Illegal argument: {}", ex.getMessage());
        return pd;
    }

    // ─── FIX: Spring Data throws this when findById(null) ────
    // InvalidDataAccessApiUsageException wraps IllegalArgumentException
    // but IS NOT an IllegalArgumentException itself — it's DataAccessException
    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ProblemDetail handleInvalidDataAccess(InvalidDataAccessApiUsageException ex) {
        String msg = ex.getRootCause() != null
            ? ex.getRootCause().getMessage() : ex.getMessage();

        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setType(URI.create("/errors/invalid-argument"));
        pd.setTitle("Invalid Data Access");
        pd.setDetail("Invalid query parameter: " + msg);
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.warn("Invalid data access: {}", msg);
        return pd;
    }

    // ─── FIX: Other DB/JPA errors → 500 with proper message ──
    @ExceptionHandler(DataAccessException.class)
    public ProblemDetail handleDataAccess(DataAccessException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(500);
        pd.setType(URI.create("/errors/data-access"));
        pd.setTitle("Database Error");
        pd.setDetail("A database error occurred. Please try again.");
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.error("DataAccessException: {}", ex.getMessage(), ex);
        return pd;
    }

    // ─── FIX: Malformed JSON body ─────────────────────────────
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformedJson(HttpMessageNotReadableException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setType(URI.create("/errors/malformed-request"));
        pd.setTitle("Malformed Request Body");
        pd.setDetail("Request body is missing or not valid JSON.");
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.warn("Malformed request body: {}", ex.getMessage());
        return pd;
    }

    // ─── Missing Request Parameters ───────────────────────────
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setType(URI.create("/errors/missing-parameter"));
        pd.setTitle("Missing Request Parameter");
        pd.setDetail("Required parameter '" + ex.getParameterName() + "' is missing.");
        pd.setProperty("correlationId", MDC.get("correlationId"));
        return pd;
    }

    // ─── Generic Fallback ─────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        ProblemDetail pd = ProblemDetail.forStatus(500);
        pd.setType(URI.create("/errors/internal"));
        pd.setTitle("Internal Server Error");
        pd.setDetail("An unexpected error occurred");
        pd.setProperty("correlationId", MDC.get("correlationId"));
        log.error("Unhandled exception [correlationId={}]", MDC.get("correlationId"), ex);
        return pd;
    }
}
