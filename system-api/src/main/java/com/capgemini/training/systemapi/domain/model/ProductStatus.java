package com.capgemini.training.systemapi.domain.model;

/**
 * Product lifecycle status — Sealed enum for exhaustive pattern matching (Java 21).
 * Day 1 — Java 21 Feature: Sealed types + Pattern Matching switch.
 */
public enum ProductStatus {
    DRAFT,
    ACTIVE,
    ARCHIVED
}
