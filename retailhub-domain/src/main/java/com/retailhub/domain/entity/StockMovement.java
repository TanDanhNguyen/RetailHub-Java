package com.retailhub.domain.entity;

import com.retailhub.domain.enums.StockMovementType;

import java.time.Instant;

public class StockMovement extends BaseEntity {

    private Long productId;
    private Long warehouseId;
    private StockMovementType type;
    private int quantityChange;
    private int quantityAfter;
    private String reason;
    private Instant occurredAt;

    protected StockMovement() {
    }

    private StockMovement(
            Long id,
            Long productId,
            Long warehouseId,
            StockMovementType type,
            int quantityChange,
            int quantityAfter,
            String reason,
            Instant occurredAt
    ) {
        super(id);

        this.productId = validateId(productId, "Product ID");
        this.warehouseId = validateId(warehouseId, "Warehouse ID");
        this.type = validateType(type);
        this.quantityChange = validateQuantityChange(
                type,
                quantityChange
        );
        this.quantityAfter = validateQuantityAfter(quantityAfter);
        this.reason = normalizeReason(reason);
        this.occurredAt = validateOccurredAt(occurredAt);
    }

    public static StockMovement create(
            Long productId,
            Long warehouseId,
            StockMovementType type,
            int quantityChange,
            int quantityAfter,
            String reason
    ) {
        return new StockMovement(
                null,
                productId,
                warehouseId,
                type,
                quantityChange,
                quantityAfter,
                reason,
                Instant.now()
        );
    }

    public static StockMovement reconstitute(
            Long id,
            Long productId,
            Long warehouseId,
            StockMovementType type,
            int quantityChange,
            int quantityAfter,
            String reason,
            Instant occurredAt
    ) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Stock movement ID must be greater than zero"
            );
        }

        return new StockMovement(
                id,
                productId,
                warehouseId,
                type,
                quantityChange,
                quantityAfter,
                reason,
                occurredAt
        );
    }

    private Long validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero"
            );
        }

        return id;
    }

    private StockMovementType validateType(StockMovementType type) {
        if (type == null) {
            throw new IllegalArgumentException(
                    "Stock movement type must not be null"
            );
        }

        return type;
    }

    private int validateQuantityChange(
            StockMovementType type,
            int quantityChange
    ) {
        if (quantityChange == 0) {
            throw new IllegalArgumentException(
                    "Quantity change must not be zero"
            );
        }

        if (type == StockMovementType.IN && quantityChange < 0) {
            throw new IllegalArgumentException(
                    "IN movement quantity must be positive"
            );
        }

        if (type == StockMovementType.OUT && quantityChange > 0) {
            throw new IllegalArgumentException(
                    "OUT movement quantity must be negative"
            );
        }

        return quantityChange;
    }

    private int validateQuantityAfter(int quantityAfter) {
        if (quantityAfter < 0) {
            throw new IllegalArgumentException(
                    "Quantity after movement must not be negative"
            );
        }

        return quantityAfter;
    }

    private String normalizeReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return null;
        }

        return reason.trim();
    }

    private Instant validateOccurredAt(Instant occurredAt) {
        if (occurredAt == null) {
            throw new IllegalArgumentException(
                    "Occurred at must not be null"
            );
        }

        return occurredAt;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public StockMovementType getType() {
        return type;
    }

    public int getQuantityChange() {
        return quantityChange;
    }

    public int getQuantityAfter() {
        return quantityAfter;
    }

    public String getReason() {
        return reason;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}