package com.retailhub.application.dto.inventory;

public record IssueStockCommand(
        Long productId,
        Long warehouseId,
        int quantity,
        String reason
) {
}