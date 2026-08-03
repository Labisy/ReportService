package ru.stepchenkov.builder;

import org.assertj.core.api.Assertions;
import org.jooq.Condition;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.stepchenkov.entity.AmountSearchType;
import ru.stepchenkov.entity.operations.OperationSearchRq;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static ru.dev.reporting.jooq.tables.Operations.OPERATIONS;

class OperationConditionBuilderTest {

    private final OperationConditionBuilder builder = new OperationConditionBuilder();

    @Test
    void shouldReturnNoConditionWhenAllFieldsEmpty() {
        OperationSearchRq request = OperationSearchRq.builder()
                .build();

        Condition condition = builder.build(request);

        Assertions.assertThat(condition)
                .isEqualTo(DSL.noCondition());
    }

    @Test
    void shouldBuildEqualConditionForStatus() {
        OperationSearchRq request = OperationSearchRq.builder()
                .status("NEW")
                .build();

        Condition condition = builder.build(request);
        Condition expected = OPERATIONS.STATUS.eq("NEW");

        Assertions.assertThat(condition).isEqualTo(expected);
    }

    @ParameterizedTest
    @EnumSource(AmountSearchType.class)
    void shouldBuildCorrectAmountConditionForEachType(AmountSearchType type) {
        OperationSearchRq request = OperationSearchRq.builder()
                .amount(BigDecimal.valueOf(1000))
                .amountSearchType(type)
                .build();

        Condition condition = builder.build(request);

        Assertions.assertThat(condition)
                .isNotNull();
    }

    @Test
    void shouldIgnoreAmountWhenSearchTypeIsMissing() {
        OperationSearchRq request = OperationSearchRq.builder()
                .amount(BigDecimal.valueOf(1000))
                .build();

        Condition condition = builder.build(request);

        Assertions.assertThat(condition)
                .isEqualTo(DSL.noCondition());
    }

    @Test
    void shouldIgnoreBlankStringFields() {
        OperationSearchRq request = OperationSearchRq.builder()
                .externalId("   ")
                .build();

        Condition condition = builder.build(request);

        Assertions.assertThat(condition)
                .isEqualTo(DSL.noCondition());
    }

    @Test
    void shouldBuildBetweenConditionWhenBothDatesPresent() {
        OperationSearchRq request = OperationSearchRq.builder()
                .operationDateFrom(LocalDateTime.of(2026, 1, 1, 0, 0))
                .operationDateTo(LocalDateTime.of(2026, 2, 1, 0, 0))
                .build();

        Condition condition = builder.build(request);

        Assertions.assertThat(condition.toString())
                .contains("between");
    }

    @Test
    void shouldCombineMultipleConditionsWithAnd() {
        OperationSearchRq request = OperationSearchRq.builder()
                .status("NEW")
                .currency("RUB")
                .build();

        Condition condition = builder.build(request);

        Assertions.assertThat(condition.toString())
                .contains("and");
    }
}