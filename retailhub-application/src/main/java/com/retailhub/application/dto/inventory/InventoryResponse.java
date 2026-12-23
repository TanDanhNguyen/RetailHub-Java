package com.retailhub.application.dto.inventory;

public record InventoryResponse(
        Long id,
        Long productId,
        Long warehouseId,
        int quantity
) {
}