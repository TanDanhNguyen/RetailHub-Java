package com.retailhub.domain.order;

import com.retailhub.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    @Test
    void shouldCreateDraftOrder() {
        Order order = createOrder();

        assertThat(order.getOrderNumber()).startsWith("ORD-");
        assertThat(order.getCustomerId()).isEqualTo(1L);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DRAFT);
        assertThat(order.getTotalAmount().amount())
                .isEqualByComparingTo("0.00");
        assertThat(order.getItems()).isEmpty();
    }

    @Test
    void shouldRejectInvalidCustomerId() {
        assertThatThrownBy(() -> Order.create(0L, null, "USD"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Customer ID must be positive");
    }

    @Test
    void shouldAddItemAndUpdateTotalAmount() {
        Order order = createOrder();

        order.addItem(createItem(1L, "100.00", 2));
        order.addItem(createItem(2L, "50.00", 3));

        assertThat(order.getItems()).hasSize(2);
        assertThat(order.getTotalAmount().amount())
                .isEqualByComparingTo("350.00");
    }

    @Test
    void shouldRemoveItemAndRecalculateTotalAmount() {
        Order order = createOrder();

        order.addItem(createItem(1L, "100.00", 2));
        order.addItem(createItem(2L, "50.00", 3));

        order.removeItem(1L);

        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getItems().getFirst().getProductId())
                .isEqualTo(2L);
        assertThat(order.getTotalAmount().amount())
                .isEqualByComparingTo("150.00");
    }

    @Test
    void shouldRejectDuplicateProduct() {
        Order order = createOrder();

        order.addItem(createItem(1L, "100.00", 1));

        assertThatThrownBy(() ->
                order.addItem(createItem(1L, "200.00", 1))
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product already exists in order");
    }

    @Test
    void shouldRejectItemWithDifferentCurrency() {
        Order order = createOrder();

        assertThatThrownBy(() ->
                order.addItem(new OrderItem(
                        1L,
                        "SKU-001",
                        "Laptop",
                        Money.of(new BigDecimal("100.00"), "EUR"),
                        1
                ))
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectRemovingNonExistingItem() {
        Order order = createOrder();

        assertThatThrownBy(() -> order.removeItem(999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order item not found");
    }

    @Test
    void shouldRejectModifyingItemsAfterSubmission() {
        Order order = createOrder();
        order.addItem(createItem(1L, "100.00", 1));
        order.submit();

        assertThatThrownBy(() ->
                order.addItem(createItem(2L, "50.00", 1))
        ).isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() ->
                order.removeItem(1L)
        ).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldRejectSubmittingEmptyOrder() {
        Order order = createOrder();

        assertThatThrownBy(order::submit)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Order must contain at least one item");
    }

    @Test
    void shouldTransitionThroughValidStatuses() {
        Order order = createOrder();
        order.addItem(createItem(1L, "100.00", 1));

        order.submit();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);

        order.confirm();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);

        order.startProcessing();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PROCESSING);

        order.complete();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        Order order = createOrder();

        assertThatThrownBy(order::confirm)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Order must be in PENDING status");

        assertThatThrownBy(order::startProcessing)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Order must be in CONFIRMED status");

        assertThatThrownBy(order::complete)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Order must be in PROCESSING status");
    }

    @Test
    void shouldCancelPendingOrder() {
        Order order = createOrder();
        order.addItem(createItem(1L, "100.00", 1));
        order.submit();

        order.cancel();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldCancelConfirmedOrder() {
        Order order = createOrder();
        order.addItem(createItem(1L, "100.00", 1));
        order.submit();
        order.confirm();

        order.cancel();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldRejectCancellingCompletedOrder() {
        Order order = createOrder();
        order.addItem(createItem(1L, "100.00", 1));
        order.submit();
        order.confirm();
        order.startProcessing();
        order.complete();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Order cannot be cancelled in current status");
    }

    @Test
    void shouldExposeItemsAsUnmodifiableList() {
        Order order = createOrder();
        order.addItem(createItem(1L, "100.00", 1));

        assertThatThrownBy(() ->
                order.getItems().clear()
        ).isInstanceOf(UnsupportedOperationException.class);
    }

    private Order createOrder() {
        return Order.create(1L, null, "USD");
    }

    private OrderItem createItem(
            Long productId,
            String price,
            int quantity
    ) {
        return new OrderItem(
                productId,
                "SKU-" + productId,
                "Product " + productId,
                Money.of(new BigDecimal(price), "USD"),
                quantity
        );
    }
}