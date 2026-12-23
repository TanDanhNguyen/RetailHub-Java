package com.retailhub.domain.order;
import com.retailhub.domain.entity.BaseEntity;
import com.retailhub.domain.valueobject.Money;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Order extends BaseEntity {

    private String orderNumber;
    private Long customerId;
    private OrderStatus status;
    private Money totalAmount;
    private String notes;
    private final List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    private Order(Long customerId, String notes, Money initialAmount) {
        this.orderNumber = generateOrderNumber();
        this.customerId = validateCustomerId(customerId);
        this.status = OrderStatus.DRAFT;
        this.totalAmount = Objects.requireNonNull(
                initialAmount,
                "Initial amount must not be null"
        );
        this.notes = normalizeNotes(notes);
    }

    public static Order create(Long customerId, String notes, String currencyCode) {
        Money initialAmount = Money.of(
                java.math.BigDecimal.ZERO,
                currencyCode
        );

        return new Order(customerId, notes, initialAmount);
    }

    public void addItem(OrderItem item) {
        ensureDraft();

        Objects.requireNonNull(item, "Order item must not be null");

        if (items.stream().anyMatch(existing ->
                existing.getProductId().equals(item.getProductId()))) {
            throw new IllegalArgumentException(
                    "Product already exists in order"
            );
        }

        totalAmount = totalAmount.add(item.getLineTotal());
        items.add(item);
    }

    public void removeItem(Long productId) {
        ensureDraft();

        boolean removed = items.removeIf(item ->
                item.getProductId().equals(productId)
        );

        if (!removed) {
            throw new IllegalArgumentException(
                    "Order item not found"
            );
        }

        recalculateTotal();
    }

    public void submit() {
        ensureDraft();

        if (items.isEmpty()) {
            throw new IllegalStateException(
                    "Order must contain at least one item"
            );
        }

        status = OrderStatus.PENDING;
    }

    public void confirm() {
        ensureStatus(OrderStatus.PENDING);
        status = OrderStatus.CONFIRMED;
    }

    public void startProcessing() {
        ensureStatus(OrderStatus.CONFIRMED);
        status = OrderStatus.PROCESSING;
    }

    public void complete() {
        ensureStatus(OrderStatus.PROCESSING);
        status = OrderStatus.COMPLETED;
    }

    public void cancel() {
        if (status != OrderStatus.PENDING
                && status != OrderStatus.CONFIRMED
                && status != OrderStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Order cannot be cancelled in current status"
            );
        }

        status = OrderStatus.CANCELLED;
    }

    private void ensureDraft() {
        ensureStatus(OrderStatus.DRAFT);
    }

    private void ensureStatus(OrderStatus expected) {
        if (status != expected) {
            throw new IllegalStateException(
                    "Order must be in " + expected + " status"
            );
        }
    }

    private void recalculateTotal() {
        totalAmount = items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(
                        Money.of(
                                java.math.BigDecimal.ZERO,
                                totalAmount.currency().getCurrencyCode()
                        ),
                        Money::add
                );
    }

    private static Long validateCustomerId(Long customerId) {
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive"
            );
        }

        return customerId;
    }

    private static String normalizeNotes(String notes) {
        return notes == null || notes.isBlank()
                ? null
                : notes.trim();
    }

    private static String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    public static Order reconstitute(
            Long id,
            String orderNumber,
            Long customerId,
            OrderStatus status,
            Money totalAmount,
            String notes,
            List<OrderItem> items
    ) {
        Order order = new Order(customerId, notes, totalAmount);

        order.setId(id);
        order.orderNumber = Objects.requireNonNull(
                orderNumber,
                "Order number must not be null"
        );
        order.status = Objects.requireNonNull(
                status,
                "Order status must not be null"
        );

        Objects.requireNonNull(items, "Order items must not be null");

        order.items.addAll(items);

        return order;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public String getNotes() {
        return notes;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}