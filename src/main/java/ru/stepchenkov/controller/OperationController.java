package ru.stepchenkov.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.stepchenkov.entity.PageResponse;
import ru.stepchenkov.entity.operations.OperationSearchRq;
import ru.stepchenkov.entity.operations.OperationSearchRs;
import ru.stepchenkov.service.OperationService;

@Slf4j
@RestController
@RequestMapping("/api/v1/operations")
@RequiredArgsConstructor
public class OperationController {
    private final OperationService operationService;

    @GetMapping("/{id}")
    public ResponseEntity<OperationSearchRs> getOperationById(@PathVariable Long id) {
        return ResponseEntity.ok(operationService.getOperationById(id));
    }

    @GetMapping
    public PageResponse<OperationSearchRs> getOperations(
            @ModelAttribute OperationSearchRq request,
            @PageableDefault(size = 20, sort = "operationDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(operationService.getOperations(request, pageable));
    }
}
