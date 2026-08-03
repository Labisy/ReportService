package ru.stepchenkov.entity.operations;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OperationSearchRs{
    private Long id;
    private String externalId;
    private Long importFileId;
    private String operationType;
    private String category;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String payload;
    private LocalDateTime operationDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
