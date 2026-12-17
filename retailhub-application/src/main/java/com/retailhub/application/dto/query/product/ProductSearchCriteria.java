package com.retailhub.application.dto.query.product;

import com.retailhub.common.pagination.PageRequest;

import java.math.BigDecimal;

public record ProductSearchCriteria(
        PageRequest pageRequest,
        Long categoryId,
        Boolean active,
        BigDecimal minPrice,
        BigDecimal maxPrice
) {
    public ProductSearchCriteria {
        if (pageRequest == null) {
            pageRequest = PageRequest.defaultRequest();
        }

        if (categoryId != null && categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be greater than zero"
            );
        }

        if (minPrice != null && minPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Minimum price must not be negative"
            );
        }

        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Maximum price must not be negative"
            );
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price must not exceed maximum price"
            );
        }
    }
}