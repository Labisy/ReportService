package ru.stepchenkov.entity;

import java.time.LocalDateTime;

public record OperationHistory(
        Long id,
        Long operationId,
        String changedField,
        String oldValue,
        String newValue,
        String changedBy,
        String changeReason,
        LocalDateTime changedAt
) {}
