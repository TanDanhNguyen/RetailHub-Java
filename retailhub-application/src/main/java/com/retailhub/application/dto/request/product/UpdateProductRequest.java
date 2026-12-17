package com.retailhub.application.dto.request.product;

import java.math.BigDecimal;

public record UpdateProductRequest(
        Long categoryId,
        String name,
        String description,
        BigDecimal price,
        String currencyCode,
        int stockQuantity
) {
}