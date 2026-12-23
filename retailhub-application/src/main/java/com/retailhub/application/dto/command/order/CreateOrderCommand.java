package com.retailhub.application.dto.command.order;

public record CreateOrderCommand(
        Long customerId,
        String notes,
        String currencyCode
) {
}