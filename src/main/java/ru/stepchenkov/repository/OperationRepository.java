package ru.stepchenkov.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.SortField;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import ru.dev.reporting.jooq.tables.records.OperationsRecord;
import ru.stepchenkov._util.config.thread.DbConcurrencyGate;
import ru.stepchenkov.builder.OperationConditionBuilder;
import ru.stepchenkov.entity.operations.OperationSearchRq;
import ru.stepchenkov.mapper.OperationSortMapper;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static ru.dev.reporting.jooq.Tables.OPERATIONS;

@Slf4j
@Repository
@RequiredArgsConstructor
public class OperationRepository {

    private final DSLContext dsl;
    private final Executor virtualExecutor;
    private final DbConcurrencyGate dbGate;
    private final OperationConditionBuilder conditionBuilder;
    private final OperationSortMapper sortMapper;

    public Optional<OperationsRecord> findById(Long id) {
        return dsl.selectFrom(OPERATIONS)
                .where(OPERATIONS.ID.eq(id))
                .fetchOptional();
    }

    public Page<OperationsRecord> search(OperationSearchRq request, Pageable pageable) {
        Condition condition = conditionBuilder.build(request);
        List<SortField<?>> sortFields = sortMapper.map(pageable.getSort());

        CompletableFuture<Long> totalFuture = CompletableFuture.supplyAsync(() ->
                        dbGate.withPermit(() ->
                                dsl.selectCount().from(OPERATIONS).where(condition).fetchOne(0, long.class)),
                virtualExecutor);

        CompletableFuture<List<OperationsRecord>> contentFuture = CompletableFuture.supplyAsync(() ->
                        dbGate.withPermit(() ->
                                dsl.selectFrom(OPERATIONS)
                                        .where(condition)
                                        .orderBy(sortFields)
                                        .limit(pageable.getPageSize())
                                        .offset(pageable.getOffset())
                                        .fetch()),
                virtualExecutor);

        CompletableFuture.allOf(totalFuture, contentFuture).join();
        return new PageImpl<>(contentFuture.join(), pageable, totalFuture.join());
    }
}
