package ru.stepchenkov.repository;

import liquibase.Liquibase;
import org.assertj.core.api.Assertions;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.dev.reporting.jooq.tables.records.OperationsRecord;
import ru.stepchenkov.builder.OperationConditionBuilder;
import ru.stepchenkov.entity.AmountSearchType;
import ru.stepchenkov.entity.operations.OperationSearchRq;
import ru.stepchenkov.mapper.OperationSortMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static ru.dev.reporting.jooq.tables.Operations.OPERATIONS;

@SpringBootTest
@Testcontainers
class OperationRepositoryIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_db");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private DSLContext dsl;
    private OperationRepository repository;

    @BeforeEach
    void setUp() {
        repository = new OperationRepository(dsl, new OperationConditionBuilder(), new OperationSortMapper());
        dsl.deleteFrom(OPERATIONS).execute();
    }

    @Test
    void shouldFindOperationByAmountGreaterOrEqual() {
        insertOperation("EXT-1", BigDecimal.valueOf(1000), "NEW");
        insertOperation("EXT-2", BigDecimal.valueOf(500), "NEW");

        OperationSearchRq request = OperationSearchRq.builder()
                .amount(BigDecimal.valueOf(800))
                .amountSearchType(AmountSearchType.GREATER_OR_EQUAL)
                .build();

        Page<OperationsRecord> result = repository.search(request, PageRequest.of(0, 10));

        Assertions.assertThat(result.getContent()).hasSize(1);
        Assertions.assertThat(result.getContent().get(0).getExternalId()).isEqualTo("EXT-1");
    }

    @Test
    void shouldReturnEmptyPageWhenNoMatch() {
        OperationSearchRq request = OperationSearchRq.builder()
                .status("NONEXISTENT")
                .build();

        Page<OperationsRecord> result = repository.search(request, PageRequest.of(0, 10));

        Assertions.assertThat(result.getContent()).isEmpty();
        Assertions.assertThat(result.getTotalElements()).isZero();
    }

    @Test
    void shouldSortByAmountDescending() {
        insertOperation("EXT-1", BigDecimal.valueOf(100), "NEW");
        insertOperation("EXT-2", BigDecimal.valueOf(300), "NEW");

        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "amount"));
        Page<OperationsRecord> result = repository.search(OperationSearchRq.builder().build(), pageable);

        Assertions.assertThat(result.getContent().get(0).getAmount()).isEqualByComparingTo(BigDecimal.valueOf(300));
    }

    @Test
    void shouldRespectPageSizeAndOffset() {
        for (int i = 0; i < 15; i++) {
            insertOperation("EXT-" + i, BigDecimal.valueOf(i), "NEW");
        }

        Page<OperationsRecord> result = repository.search(
                OperationSearchRq.builder().build(), PageRequest.of(1, 10));

        Assertions.assertThat(result.getContent()).hasSize(5);
        Assertions.assertThat(result.getTotalElements()).isEqualTo(15);
    }

    private void insertOperation(String externalId, BigDecimal amount, String status) {
        dsl.insertInto(OPERATIONS)
                .set(OPERATIONS.EXTERNAL_ID, externalId)
                .set(OPERATIONS.OPERATION_TYPE, "PAYMENT")
                .set(OPERATIONS.AMOUNT, amount)
                .set(OPERATIONS.STATUS, status)
                .set(OPERATIONS.OPERATION_DATE, LocalDateTime.now())
                .execute();
    }
}