package ru.stepchenkov.service;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.dev.reporting.jooq.tables.records.OperationsRecord;
import ru.stepchenkov.entity.operations.OperationSearchRq;
import ru.stepchenkov.entity.operations.OperationSearchRs;
import ru.stepchenkov._util.exception.OperationNotFoundException;
import ru.stepchenkov.mapper.OperationsMapper;
import ru.stepchenkov.repository.OperationRepository;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class OperationServiceTest {

    @Mock
    private OperationRepository operationRepository;

    @Mock
    private OperationsMapper operationsMapper;

    @InjectMocks
    private OperationService operationService;

    @Test
    void shouldReturnOperationWhenFound() {
        OperationsRecord record = new OperationsRecord();
        record.setId(1L);
        OperationSearchRs expected = OperationSearchRs.builder().id(1L).build();

        Mockito.when(operationRepository.findById(1L)).thenReturn(Optional.of(record));
        Mockito.when(operationsMapper.toResponse(record)).thenReturn(expected);

        OperationSearchRs result = operationService.getOperationById(1L);

        Assertions.assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenMissing() {
        Mockito.when(operationRepository.findById(99L)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> operationService.getOperationById(99L))
                .isInstanceOf(OperationNotFoundException.class);
    }

    @Test
    void shouldDelegateSearchToRepositoryAndMapResults() {
        OperationSearchRq request = OperationSearchRq.builder().status("NEW").build();
        Pageable pageable = PageRequest.of(0, 10);
        OperationsRecord record = new OperationsRecord();

        Mockito.when(operationRepository.search(request, pageable))
                .thenReturn(new PageImpl<>(List.of(record)));
        Mockito.when(operationsMapper.toResponse(record))
                .thenReturn(OperationSearchRs.builder().build());

        Page<OperationSearchRs> result = operationService.getOperations(request, pageable);

        Assertions.assertThat(result.getContent()).hasSize(1);
        Mockito.verify(operationRepository).search(request, pageable);
    }
}