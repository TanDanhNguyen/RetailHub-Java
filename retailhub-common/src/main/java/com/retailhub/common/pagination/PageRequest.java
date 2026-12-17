package com.retailhub.common.pagination;

public record PageRequest(
        int page,
        int size,
        String sortBy,
        SortDirection sortDirection
) {
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    public PageRequest {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must not be negative"
            );
        }

        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (sortBy == null || sortBy.isBlank()) {
            throw new IllegalArgumentException(
                    "Sort field must not be blank"
            );
        }

        if (sortDirection == null) {
            throw new IllegalArgumentException(
                    "Sort direction must not be null"
            );
        }

        sortBy = sortBy.trim();
    }

    public static PageRequest defaultRequest() {
        return new PageRequest(
                DEFAULT_PAGE,
                DEFAULT_SIZE,
                "createdAt",
                SortDirection.DESC
        );
    }
}