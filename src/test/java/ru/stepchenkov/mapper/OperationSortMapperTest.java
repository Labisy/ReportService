package ru.stepchenkov.mapper;

import org.assertj.core.api.Assertions;
import org.jooq.SortField;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.List;

class OperationSortMapperTest {

    private final OperationSortMapper mapper = new OperationSortMapper();

    @Test
    void shouldReturnDefaultSortWhenUnsorted() {
        List<SortField<?>> result = mapper.map(Sort.unsorted());
        Assertions.assertThat(result)
                .hasSize(1);
    }

    @Test
    void shouldMapKnownPropertyToJooqField() {
        Sort sort = Sort.by(Sort.Direction.ASC, "amount");

        List<SortField<?>> result = mapper.map(sort);
        Assertions.assertThat(result).hasSize(1);
    }

    @Test
    void shouldThrowExceptionForUnknownProperty() {
        Sort sort = Sort.by("nonExistentField");

        Assertions.assertThatThrownBy(() -> mapper.map(sort))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nonExistentField");
    }

    @Test
    void shouldMapMultipleSortOrders() {
        Sort sort = Sort.by(Sort.Direction.DESC, "amount")
                .and(Sort.by(Sort.Direction.ASC, "status"));

        List<SortField<?>> result = mapper.map(sort);
        Assertions.assertThat(result).hasSize(2);
    }
}