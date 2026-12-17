package com.retailhub.common.pagination;

import java.util.List;

public record PageResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public PageResult {
        content = List.copyOf(content);

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must not be negative"
            );
        }

        if (size < 1) {
            throw new IllegalArgumentException(
                    "Page size must be greater than zero"
            );
        }

        if (totalElements < 0 || totalPages < 0) {
            throw new IllegalArgumentException(
                    "Total elements and pages must not be negative"
            );
        }
    }

    public boolean first() {
        return page == 0;
    }

    public boolean last() {
        return totalPages == 0 || page >= totalPages - 1;
    }
}