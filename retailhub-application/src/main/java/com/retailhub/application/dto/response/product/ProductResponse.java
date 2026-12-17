package com.retailhub.application.dto.response.product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        Long categoryId,
        String sku,
        String name,
        String description,
        BigDecimal price,
        String currencyCode,
        int stockQuantity,
        boolean active
) {
}