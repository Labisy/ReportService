package ru.stepchenkov.entity;

import java.time.LocalDateTime;

public record ImportFile(
        Long id,
        String fileName,
        String sourceType,
        String status,
        Integer recordsCount,
        String errorMessage,
        LocalDateTime receivedAt,
        LocalDateTime processedAt
) {}
