package ru.stepchenkov.mapper;

import org.jooq.Field;
import org.jooq.SortField;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static ru.dev.reporting.jooq.Tables.OPERATIONS;

@Component
public class OperationSortMapper {

    private static final Map<String, Field<?>> SORT_FIELDS = Map.of(
            "id", OPERATIONS.ID,
            "externalId", OPERATIONS.EXTERNAL_ID,
            "operationType", OPERATIONS.OPERATION_TYPE,
            "category", OPERATIONS.CATEGORY,
            "amount", OPERATIONS.AMOUNT,
            "currency", OPERATIONS.CURRENCY,
            "status", OPERATIONS.STATUS,
            "operationDate", OPERATIONS.OPERATION_DATE,
            "createdAt", OPERATIONS.CREATED_AT,
            "updatedAt", OPERATIONS.UPDATED_AT
    );

    public List<SortField<?>> map(Sort sort) {
        if (sort == null || sort.isUnsorted()) return List.of(OPERATIONS.OPERATION_DATE.desc());

        return sort.stream()
                .map(order -> {
                    Field<?> field = SORT_FIELDS.get(order.getProperty());
                    if (field == null) throw new IllegalArgumentException("Unsupported sort property: " + order.getProperty());

                    return order.isAscending() ? field.asc() : field.desc();
                }).toList();
    }
}
