package com.retailhub.infrastructure.persistence.mapper.order;

import com.retailhub.domain.valueobject.Money;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import com.retailhub.domain.order.OrderStatus;
import com.retailhub.infrastructure.persistence.entity.order.OrderJpaEntity;
import com.retailhub.infrastructure.persistence.entity.order.OrderItemJpaEntity;
import org.springframework.stereotype.Component;

import java.util.Currency;
import java.util.List;

@Component
public class OrderMapper {

    public Order toDomain(OrderJpaEntity entity) {
        List<OrderItem> items = entity.getItems()
                .stream()
                .map(this::toDomain)
                .toList();

        return Order.reconstitute(
                entity.getId(),
                entity.getOrderNumber(),
                entity.getCustomerId(),
                OrderStatus.valueOf(entity.getStatus()),
                Money.of(
                        entity.getTotalAmount(),
                        entity.getCurrencyCode()
                ),
                entity.getNotes(),
                items
        );
    }

    public OrderItem toDomain(OrderItemJpaEntity entity) {
        return OrderItem.reconstitute(
                entity.getId(),
                entity.getProductId(),
                entity.getSku(),
                entity.getProductName(),
                Money.of(
                        entity.getUnitPrice(),
                        entity.getCurrencyCode()
                ),
                entity.getQuantity()
        );
    }

    public OrderJpaEntity toJpaEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity(
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getStatus().name(),
                order.getTotalAmount().amount(),
                order.getTotalAmount().currency().getCurrencyCode(),
                order.getNotes()
        );

        order.getItems()
                .stream()
                .map(this::toJpaEntity)
                .forEach(entity::addItem);

        return entity;
    }

    public OrderItemJpaEntity toJpaEntity(OrderItem item) {
        return new OrderItemJpaEntity(
                item.getProductId(),
                item.getSku(),
                item.getProductName(),
                item.getUnitPrice().amount(),
                item.getUnitPrice().currency().getCurrencyCode(),
                item.getQuantity()
        );
    }
}