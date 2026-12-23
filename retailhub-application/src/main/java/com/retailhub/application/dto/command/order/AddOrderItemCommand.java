package com.retailhub.application.dto.command.order;

public record AddOrderItemCommand(
        Long orderId,
        Long productId,
        int quantity
) {
}