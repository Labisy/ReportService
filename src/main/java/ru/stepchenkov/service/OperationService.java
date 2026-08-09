package ru.stepchenkov.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.stepchenkov.entity.operations.OperationSearchRq;
import ru.stepchenkov._util.exception.OperationNotFoundException;
import ru.stepchenkov.mapper.OperationsMapper;
import ru.stepchenkov.entity.operations.OperationSearchRs;
import ru.stepchenkov.repository.OperationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationService {

    private final OperationRepository operationRepository;
    private final OperationsMapper operationMapper;

    public OperationSearchRs getOperationById(Long id) {
        return operationRepository.findById(id)
                .map(operationMapper::toResponse)
                .orElseThrow(() -> new OperationNotFoundException(id.toString()));
    }

    public Page<OperationSearchRs> getOperations(OperationSearchRq request, Pageable pageable) {
        log.info("Searching operations with filter, page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return operationRepository.search(request, pageable)
                .map(operationMapper::toResponse);
    }
}
