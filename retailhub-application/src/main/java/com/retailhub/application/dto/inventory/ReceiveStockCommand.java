package com.retailhub.application.dto.inventory;

public record ReceiveStockCommand(
        Long productId,
        Long warehouseId,
        int quantity,
        String reason
) {
}