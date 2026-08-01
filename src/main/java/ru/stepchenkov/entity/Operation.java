package ru.stepchenkov.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Operation(
        Long id,
        String externalId,
        Long importFileId,
        String operationType,
        String category,
        BigDecimal amount,
        String currency,
        String status,
        String payload,
        LocalDateTime operationDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
