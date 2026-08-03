package ru.stepchenkov.mapper;

import org.jooq.JSONB;
import org.mapstruct.Mapper;
import ru.dev.reporting.jooq.tables.records.OperationsRecord;
import ru.stepchenkov.entity.operations.OperationSearchRs;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OperationsMapper {

    OperationSearchRs toResponse(OperationsRecord operation);

    List<OperationSearchRs> toResponseList(List<OperationsRecord> operations);

    default String map(JSONB value) {
        return value != null ? value.data() : null;
    }
}
