package ru.stepchenkov.builder;

import lombok.extern.slf4j.Slf4j;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Component;
import ru.stepchenkov.entity.AmountSearchType;
import ru.stepchenkov.entity.operations.OperationSearchRq;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static ru.dev.reporting.jooq.Tables.OPERATIONS;

@Slf4j
@Component
public class OperationConditionBuilder {

    public Condition build(OperationSearchRq request) {
        List<Condition> conditions = new ArrayList<>();

        addIfPresent(conditions, request.getId(), OPERATIONS.ID::eq);
        addIfPresent(conditions, request.getExternalId(), OPERATIONS.EXTERNAL_ID::eq);
        addIfPresent(conditions, request.getImportFileId(), OPERATIONS.IMPORT_FILE_ID::eq);
        addIfPresent(conditions, request.getOperationType(), OPERATIONS.OPERATION_TYPE::eq);
        addIfPresent(conditions, request.getCategory(), Enum::name, OPERATIONS.CATEGORY::eq);
        addIfPresent(conditions, request.getCurrency(), OPERATIONS.CURRENCY::eq);
        addIfPresent(conditions, request.getStatus(), Enum::name, OPERATIONS.STATUS::eq);

        buildAmountCondition(request).ifPresent(conditions::add);

        buildRangeCondition(OPERATIONS.OPERATION_DATE,
                request.getOperationDateFrom(), request.getOperationDateTo())
                .ifPresent(conditions::add);
        buildRangeCondition(OPERATIONS.CREATED_AT,
                request.getCreatedAtFrom(), request.getCreatedAtTo())
                .ifPresent(conditions::add);
        buildRangeCondition(OPERATIONS.UPDATED_AT,
                request.getUpdatedAtFrom(), request.getUpdatedAtTo())
                .ifPresent(conditions::add);

        return conditions.isEmpty() ? DSL.noCondition() : DSL.and(conditions);
    }

    private <S, R> void addIfPresent(List<Condition> conditions, S source,
                                     Function<S, R> extractor,
                                     Function<R, Condition> conditionFunction) {
        if (source == null) return;

        R value = extractor.apply(source);
        if (value == null) return;
        if (value instanceof String str && str.isBlank()) return;

        conditions.add(conditionFunction.apply(value));
    }

    private <T> void addIfPresent(List<Condition> conditions, T value,
                                  Function<T, Condition> conditionFunction) {
        addIfPresent(conditions, value, Function.identity(), conditionFunction);
    }

    private Optional<Condition> buildAmountCondition(OperationSearchRq request) {
        BigDecimal amount = request.getAmount();
        AmountSearchType type = request.getAmountSearchType();

        if (amount == null || type == null) return Optional.empty();
        return Optional.of(switch (type) {
            case EQUAL -> OPERATIONS.AMOUNT.eq(amount);
            case GREATER -> OPERATIONS.AMOUNT.gt(amount);
            case GREATER_OR_EQUAL -> OPERATIONS.AMOUNT.ge(amount);
            case LESS -> OPERATIONS.AMOUNT.lt(amount);
            case LESS_OR_EQUAL -> OPERATIONS.AMOUNT.le(amount);
        });
    }

    private Optional<Condition> buildRangeCondition(Field<LocalDateTime> field, LocalDateTime dateFrom, LocalDateTime dateTo) {
        if (dateFrom != null && dateTo != null) return Optional.of(field.between(dateFrom, dateTo));
        if (dateFrom != null) return Optional.of(field.ge(dateFrom));
        if (dateTo != null) return Optional.of(field.le(dateTo));
        return Optional.empty();
    }
}
