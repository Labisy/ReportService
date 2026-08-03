package ru.stepchenkov.mapper;

import org.assertj.core.api.Assertions;
import org.jooq.JSONB;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ru.dev.reporting.jooq.tables.records.OperationsRecord;
import ru.stepchenkov.entity.operations.OperationSearchRs;

import java.math.BigDecimal;

class OperationsMapperTest {

    private final OperationsMapper mapper = Mappers.getMapper(OperationsMapper.class);

    @Test
    void shouldMapAllFieldsCorrectly() {
        OperationsRecord record = new OperationsRecord();
        record.setId(1L);
        record.setAmount(BigDecimal.valueOf(500));
        record.setStatus("NEW");
        record.setPayload(JSONB.valueOf("{\"key\":\"value\"}"));

        OperationSearchRs result = mapper.toResponse(record);

        Assertions.assertThat(result.getId()).isEqualTo(1L);
        Assertions.assertThat(result.getAmount()).isEqualTo(BigDecimal.valueOf(500));
        Assertions.assertThat(result.getPayload()).isEqualTo("{\"key\":\"value\"}");
    }

    @Test
    void shouldMapNullPayloadToNull() {
        OperationsRecord record = new OperationsRecord();
        record.setPayload(null);

        OperationSearchRs result = mapper.toResponse(record);
        Assertions.assertThat(result.getPayload()).isNull();
    }
}