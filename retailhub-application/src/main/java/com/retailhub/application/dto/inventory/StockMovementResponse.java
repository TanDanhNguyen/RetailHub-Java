package com.retailhub.application.dto.inventory;

import java.time.Instant;

public record StockMovementResponse(
        Long id,
        Long productId,
        Long warehouseId,
        String type,
        int quantityChange,
        int quantityAfter,
        String reason,
        Instant occurredAt
) {
}