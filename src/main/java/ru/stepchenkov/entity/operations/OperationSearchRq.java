package ru.stepchenkov.entity.operations;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.stepchenkov.entity.AmountSearchType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OperationSearchRq {

    private Long id;
    private String externalId;
    private Long importFileId;
    private String operationType;
    private String category;

    private BigDecimal amount;
    private AmountSearchType amountSearchType;

    private String currency;
    private String status;

    private LocalDateTime operationDateFrom;
    private LocalDateTime operationDateTo;

    private LocalDateTime createdAtFrom;
    private LocalDateTime createdAtTo;

    private LocalDateTime updatedAtFrom;
    private LocalDateTime updatedAtTo;
}
