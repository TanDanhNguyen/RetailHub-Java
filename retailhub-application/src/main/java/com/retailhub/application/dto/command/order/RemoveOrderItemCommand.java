package com.retailhub.application.dto.command.order;

public record RemoveOrderItemCommand(
        Long orderId,
        Long productId
) {
}