package com.retailhub.infrastructure.persistence.mapper.order;

import com.retailhub.domain.valueobject.Money;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import com.retailhub.domain.order.OrderStatus;
import com.retailhub.infrastructure.persistence.entity.order.OrderJpaEntity;
import com.retailhub.infrastructure.persistence.entity.order.OrderItemJpaEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class OrderMapperTest {

    private final OrderMapper mapper = new OrderMapper();

    @Test
    void shouldMapNewOrderToJpaEntity() {
        Order order = createOrder();

        OrderJpaEntity entity = mapper.toJpaEntity(order);

        assertThat(entity.getOrderNumber()).isEqualTo(order.getOrderNumber());
        assertThat(entity.getCustomerId()).isEqualTo(10L);
        assertThat(entity.getStatus()).isEqualTo("DRAFT");
        assertThat(entity.getTotalAmount()).isEqualByComparingTo("250.00");
        assertThat(entity.getCurrencyCode()).isEqualTo("USD");
        assertThat(entity.getItems()).hasSize(2);
    }

    @Test
    void shouldMapOrderItemToJpaEntity() {
        OrderItem item = createItem(1L, "100.00", 2);

        OrderItemJpaEntity entity = mapper.toJpaEntity(item);

        assertThat(entity.getProductId()).isEqualTo(1L);
        assertThat(entity.getSku()).isEqualTo("SKU-1");
        assertThat(entity.getProductName()).isEqualTo("Product 1");
        assertThat(entity.getUnitPrice()).isEqualByComparingTo("100.00");
        assertThat(entity.getCurrencyCode()).isEqualTo("USD");
        assertThat(entity.getQuantity()).isEqualTo(2);
    }

    @Test
    void shouldMapOrderJpaEntityToDomain() {
        OrderJpaEntity entity = new OrderJpaEntity(
                "ORD-TEST-001",
                10L,
                "PENDING",
                new BigDecimal("250.00"),
                "USD",
                "Test order"
        );

        entity.addItem(new OrderItemJpaEntity(
                1L, "SKU-1", "Product 1",
                new BigDecimal("100.00"), "USD", 2
        ));

        entity.addItem(new OrderItemJpaEntity(
                2L, "SKU-2", "Product 2",
                new BigDecimal("50.00"), "USD", 1
        ));

        Order order = mapper.toDomain(entity);

        assertThat(order.getOrderNumber()).isEqualTo("ORD-TEST-001");
        assertThat(order.getCustomerId()).isEqualTo(10L);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getTotalAmount().amount())
                .isEqualByComparingTo("250.00");
        assertThat(order.getNotes()).isEqualTo("Test order");
        assertThat(order.getItems()).hasSize(2);
    }

    @Test
    void shouldMapOrderItemJpaEntityToDomain() {
        OrderItemJpaEntity entity = new OrderItemJpaEntity(
                1L,
                "SKU-1",
                "Product 1",
                new BigDecimal("100.00"),
                "USD",
                2
        );

        OrderItem item = mapper.toDomain(entity);

        assertThat(item.getProductId()).isEqualTo(1L);
        assertThat(item.getSku()).isEqualTo("SKU-1");
        assertThat(item.getProductName()).isEqualTo("Product 1");
        assertThat(item.getUnitPrice().amount())
                .isEqualByComparingTo("100.00");
        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(item.getLineTotal().amount())
                .isEqualByComparingTo("200.00");
    }

    private Order createOrder() {
        Order order = Order.create(10L, "Test order", "USD");
        order.addItem(createItem(1L, "100.00", 2));
        order.addItem(createItem(2L, "50.00", 1));
        return order;
    }

    private OrderItem createItem(Long productId, String price, int quantity) {
        return new OrderItem(
                productId,
                "SKU-" + productId,
                "Product " + productId,
                Money.of(new BigDecimal(price), "USD"),
                quantity
        );
    }
}