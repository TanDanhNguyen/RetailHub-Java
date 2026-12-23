package com.retailhub.application.dto.response.order;

import com.retailhub.domain.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        Long customerId,
        OrderStatus status,
        BigDecimal totalAmount,
        String currencyCode,
        String notes,
        List<OrderItemResponse> items
) {
    public OrderResponse {
        items = List.copyOf(items);
    }
}