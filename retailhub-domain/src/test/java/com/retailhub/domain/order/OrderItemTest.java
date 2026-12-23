package com.retailhub.domain.order;

import com.retailhub.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderItemTest {

    @Test
    void shouldCreateOrderItem() {
        OrderItem item = createOrderItem(2);

        assertThat(item.getProductId()).isEqualTo(1L);
        assertThat(item.getSku()).isEqualTo("SKU-001");
        assertThat(item.getProductName()).isEqualTo("Laptop");
        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(item.getUnitPrice().amount())
                .isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldCalculateLineTotal() {
        OrderItem item = createOrderItem(3);

        Money lineTotal = item.getLineTotal();

        assertThat(lineTotal.amount())
                .isEqualByComparingTo("3000.00");
        assertThat(lineTotal.currency().getCurrencyCode())
                .isEqualTo("USD");
    }

    @Test
    void shouldRejectNullProductId() {
        assertThatThrownBy(() ->
                new OrderItem(
                        null, "SKU-001", "Laptop",
                        usd("1000.00"), 1
                )
        ).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product ID must be positive");
    }

    @Test
    void shouldRejectNonPositiveProductId() {
        assertThatThrownBy(() ->
                new OrderItem(
                        0L, "SKU-001", "Laptop",
                        usd("1000.00"), 1
                )
        ).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product ID must be positive");
    }

    @Test
    void shouldRejectBlankSku() {
        assertThatThrownBy(() ->
                new OrderItem(
                        1L, " ", "Laptop",
                        usd("1000.00"), 1
                )
        ).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("SKU must not be blank");
    }

    @Test
    void shouldRejectBlankProductName() {
        assertThatThrownBy(() ->
                new OrderItem(
                        1L, "SKU-001", " ",
                        usd("1000.00"), 1
                )
        ).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product name must not be blank");
    }

    @Test
    void shouldRejectNullUnitPrice() {
        assertThatThrownBy(() ->
                new OrderItem(
                        1L, "SKU-001", "Laptop",
                        null, 1
                )
        ).isInstanceOf(NullPointerException.class)
                .hasMessage("Unit price must not be null");
    }

    @Test
    void shouldRejectNegativeUnitPrice() {
        assertThatThrownBy(() ->
                new OrderItem(
                        1L, "SKU-001", "Laptop",
                        usd("-100.00"), 1
                )
        ).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unit price must not be negative");
    }

    @Test
    void shouldRejectZeroQuantity() {
        assertThatThrownBy(() -> createOrderItem(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity must be positive");
    }

    @Test
    void shouldRejectNegativeQuantity() {
        assertThatThrownBy(() -> createOrderItem(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity must be positive");
    }

    @Test
    void shouldTrimSkuAndProductName() {
        OrderItem item = new OrderItem(
                1L,
                " SKU-001 ",
                " Laptop ",
                usd("1000.00"),
                1
        );

        assertThat(item.getSku()).isEqualTo("SKU-001");
        assertThat(item.getProductName()).isEqualTo("Laptop");
    }

    private OrderItem createOrderItem(int quantity) {
        return new OrderItem(
                1L,
                "SKU-001",
                "Laptop",
                usd("1000.00"),
                quantity
        );
    }

    private Money usd(String amount) {
        return Money.of(new BigDecimal(amount), "USD");
    }
}