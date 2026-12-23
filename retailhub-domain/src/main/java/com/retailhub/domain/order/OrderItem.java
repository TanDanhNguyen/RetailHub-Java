package com.retailhub.domain.order;

import com.retailhub.domain.entity.BaseEntity;
import com.retailhub.domain.valueobject.Money;

import java.math.BigDecimal;
import java.util.Objects;

public class OrderItem extends BaseEntity {

    private Long productId;
    private String sku;
    private String productName;
    private Money unitPrice;
    private int quantity;

    protected OrderItem() {
    }

    public OrderItem(
            Long productId,
            String sku,
            String productName,
            Money unitPrice,
            int quantity
    ) {
        this.productId = validateProductId(productId);
        this.sku = validateText(sku, "SKU");
        this.productName = validateText(productName, "Product name");
        this.unitPrice = Objects.requireNonNull(
                unitPrice,
                "Unit price must not be null"
        );

        if (unitPrice.compareTo(Money.of(
                BigDecimal.ZERO,
                unitPrice.currency().getCurrencyCode()
        )) < 0) {
            throw new IllegalArgumentException(
                    "Unit price must not be negative"
            );
        }
        this.quantity = validateQuantity(quantity);
    }

    public static OrderItem reconstitute(
            Long id,
            Long productId,
            String sku,
            String productName,
            Money unitPrice,
            int quantity
    ) {
        OrderItem item = new OrderItem(
                productId, sku, productName, unitPrice, quantity
        );
        item.setId(id);
        return item;
    }

    public Money getLineTotal() {
        return unitPrice.multiply(quantity);
    }

    private static Long validateProductId(Long productId) {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Product ID must be positive");
        }
        return productId;
    }

    private static String validateText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private static int validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        return quantity;
    }

    public Long getProductId() {
        return productId;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}