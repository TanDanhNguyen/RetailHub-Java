package com.retailhub.application.mapper.order;

import com.retailhub.application.dto.response.order.OrderItemResponse;
import com.retailhub.application.dto.response.order.OrderResponse;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import org.springframework.stereotype.Component;

@Component
public class OrderApplicationMapper {

    public OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount().amount(),
                order.getTotalAmount().currency().getCurrencyCode(),
                order.getNotes(),
                order.getItems().stream()
                        .map(this::toItemResponse)
                        .toList()
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getSku(),
                item.getProductName(),
                item.getUnitPrice().amount(),
                item.getQuantity(),
                item.getLineTotal().amount()
        );
    }
}