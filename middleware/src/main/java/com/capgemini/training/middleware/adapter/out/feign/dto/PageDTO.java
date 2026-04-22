package com.capgemini.training.middleware.adapter.out.feign.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * Day 11 — Generic Page wrapper for paginated responses from system-api.
 * Feign deserializes Spring's Page<T> into this.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PageDTO<T>(
    List<T> content,
    int totalPages,
    long totalElements,
    int number,
    int size
) {}
