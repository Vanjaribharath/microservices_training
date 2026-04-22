package com.capgemini.training.middleware.adapter.out.feign.dto;

import java.time.LocalDateTime;

/**
 * Day 11 — DTO for system-api Category response.
 */
public record CategoryDTO(Long id, String name, String description,
                          LocalDateTime createdAt, LocalDateTime updatedAt) {}
