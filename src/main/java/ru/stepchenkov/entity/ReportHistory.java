package ru.stepchenkov.entity;

import java.time.LocalDateTime;

public record ReportHistory(
        Long id,
        Long reportId,
        String oldStatus,
        String newStatus,
        String changedBy,
        String detailsJson,
        LocalDateTime changedAt
) {}