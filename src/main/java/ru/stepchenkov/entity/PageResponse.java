package ru.stepchenkov.entity;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(
        long totalElements,
        int totalPages,
        int size,
        List<T> content
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getTotalElements(),
                page.getTotalPages(),
                page.getSize(),
                page.getContent()
        );
    }
}
