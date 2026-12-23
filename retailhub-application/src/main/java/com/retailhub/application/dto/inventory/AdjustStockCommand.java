package com.retailhub.application.dto.inventory;

public record AdjustStockCommand(
        Long productId,
        Long warehouseId,
        int quantityChange,
        String reason
) {
}