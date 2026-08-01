package ru.stepchenkov.entity;

import java.time.LocalDateTime;

public record Report(
        Long id,
        String name,
        String reportType,
        String status,
        LocalDateTime periodFrom,
        LocalDateTime periodTo,
        String filePath,
        String createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
