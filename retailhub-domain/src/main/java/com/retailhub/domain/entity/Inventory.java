package com.retailhub.domain.entity;

public class Inventory extends BaseEntity {

    private Long productId;
    private Long warehouseId;
    private int quantity;
    private Long version;

    protected Inventory() {
    }

    public Inventory(
            Long productId,
            Long warehouseId,
            int quantity
    ) {
        this(null, productId, warehouseId, quantity, 0L);
    }

    private Inventory(
            Long id,
            Long productId,
            Long warehouseId,
            int quantity,
            Long version
    ) {
        super(id);

        this.productId = validateId(productId, "Product ID");
        this.warehouseId = validateId(warehouseId, "Warehouse ID");
        this.quantity = validateQuantity(quantity);
        this.version = validateVersion(version);
    }

    public static Inventory reconstitute(
            Long id,
            Long productId,
            Long warehouseId,
            int quantity,
            Long version
    ) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Inventory ID must be greater than zero"
            );
        }

        return new Inventory(
                id,
                productId,
                warehouseId,
                quantity,
                version
        );
    }

    public void receive(int quantity) {
        validatePositiveQuantity(quantity);

        this.quantity = Math.addExact(this.quantity, quantity);
    }

    public void issue(int quantity) {
        validatePositiveQuantity(quantity);

        if (quantity > this.quantity) {
            throw new IllegalArgumentException(
                    "Insufficient inventory quantity"
            );
        }

        this.quantity -= quantity;
    }

    public void adjust(int quantityChange) {
        if (quantityChange == 0) {
            throw new IllegalArgumentException(
                    "Quantity change must not be zero"
            );
        }

        int adjustedQuantity = Math.addExact(
                this.quantity,
                quantityChange
        );

        if (adjustedQuantity < 0) {
            throw new IllegalArgumentException(
                    "Inventory quantity must not be negative"
            );
        }

        this.quantity = adjustedQuantity;
    }

    private Long validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero"
            );
        }

        return id;
    }

    private int validateQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Inventory quantity must not be negative"
            );
        }

        return quantity;
    }

    private void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }
    }

    private Long validateVersion(Long version) {
        if (version == null || version < 0) {
            throw new IllegalArgumentException(
                    "Inventory version must not be null or negative"
            );
        }

        return version;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public int getQuantity() {
        return quantity;
    }

    public Long getVersion() {
        return version;
    }
}