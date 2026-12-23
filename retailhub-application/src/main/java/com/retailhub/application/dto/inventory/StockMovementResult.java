package com.retailhub.application.dto.inventory;

import com.retailhub.domain.enums.StockMovementType;

import java.time.Instant;

public record StockMovementResult(
        Long movementId,
        Long productId,
        Long warehouseId,
        StockMovementType type,
        int quantityChange,
        int quantityAfter,
        String reason,
        Instant occurredAt
) {
}