package com.retailhub.infrastructure.persistence.specification;

import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.SortDirection;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class SortFieldValidator {

    private SortFieldValidator() {
    }

    public static Sort toSort(
            PageRequest pageRequest,
            Set<String> allowedFields
    ) {
        String sortBy = pageRequest.sortBy();

        if (!allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Sorting by field '" + sortBy + "' is not allowed"
            );
        }

        Sort.Direction direction =
                pageRequest.sortDirection() == SortDirection.ASC
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Sort sort = Sort.by(direction, sortBy);

        // Add a deterministic secondary sort for stable pagination.
        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by(Sort.Direction.ASC, "id"));
        }

        return sort;
    }
}