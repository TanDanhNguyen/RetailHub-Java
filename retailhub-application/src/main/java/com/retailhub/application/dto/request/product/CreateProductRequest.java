package com.retailhub.application.dto.request.product;

import java.math.BigDecimal;

public record CreateProductRequest(
        Long categoryId,
        String sku,
        String name,
        String description,
        BigDecimal price,
        String currencyCode,
        int stockQuantity
) {
}