
package com.retailhub.domain.entity;

import com.retailhub.domain.valueobject.Money;

public class Product extends BaseEntity {

    private Long categoryId;
    private String sku;
    private String name;
    private String description;
    private Money price;
    private int stockQuantity;
    private boolean active;

    protected Product() {
    }

    public Product(
            Long categoryId,
            String sku,
            String name,
            String description,
            Money price,
            int stockQuantity
    ) {
        this(
                null,
                categoryId,
                sku,
                name,
                description,
                price,
                stockQuantity
        );
    }

    private Product(
            Long id,
            Long categoryId,
            String sku,
            String name,
            String description,
            Money price,
            int stockQuantity
    ) {
        super(id);

        this.categoryId = validateCategoryId(categoryId);
        this.sku = validateRequiredText(sku, "SKU");
        this.name = validateRequiredText(name, "Product name");
        this.description = normalizeDescription(description);
        this.price = validatePrice(price);
        this.stockQuantity = validateStockQuantity(stockQuantity);
        this.active = true;
    }

    public static Product reconstitute(
            Long id,
            Long categoryId,
            String sku,
            String name,
            String description,
            Money price,
            int stockQuantity,
            boolean active
    ) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Product ID must be greater than zero"
            );
        }

        Product product = new Product(
                id,
                categoryId,
                sku,
                name,
                description,
                price,
                stockQuantity
        );

        product.active = active;

        return product;
    }


    private Long validateCategoryId(Long categoryId) {
        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be greater than zero"
            );
        }

        return categoryId;
    }

    private String validateRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank"
            );
        }

        return value.trim();
    }

    private String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }

    private Money validatePrice(Money price) {
        if (price == null || !price.isPositive()) {
            throw new IllegalArgumentException(
                    "Product price must be greater than zero"
            );
        }

        return price;
    }

    private int validateStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity must not be negative"
            );
        }

        return stockQuantity;
    }

    public void updateDetails(String name, String description) {
        this.name = validateRequiredText(name, "Product name");
        this.description = normalizeDescription(description);
    }

    public void changePrice(Money price) {
        this.price = validatePrice(price);
    }

    public void changeCategory(Long categoryId) {
        this.categoryId = validateCategoryId(categoryId);
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        this.stockQuantity = Math.addExact(this.stockQuantity, quantity);
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (quantity > this.stockQuantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock quantity"
            );
        }

        this.stockQuantity -= quantity;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Money getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public boolean isActive() {
        return active;
    }
}
