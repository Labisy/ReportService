package ru.stepchenkov.entity.operations;

import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import ru.stepchenkov._util.validate.AmountSearchConsistent;
import ru.stepchenkov.entity.AmountSearchType;
import ru.stepchenkov.entity.CategoryType;
import ru.stepchenkov.entity.StatusType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AmountSearchConsistent
public class OperationSearchRq {

    private Long id;

    @Size(max = 100, message = "The value is too long")
    private String externalId;
    private Long importFileId;

    @Size(max = 30, message = "The value is too long")
    private String operationType;
    private CategoryType category;

    private BigDecimal amount;
    private AmountSearchType amountSearchType;

    @Size(min = 3, max = 3, message = "Invalid currency size")
    private String currency;
    private StatusType status;

    private LocalDateTime operationDateFrom;
    private LocalDateTime operationDateTo;

    private LocalDateTime createdAtFrom;
    private LocalDateTime createdAtTo;

    private LocalDateTime updatedAtFrom;
    private LocalDateTime updatedAtTo;
}
