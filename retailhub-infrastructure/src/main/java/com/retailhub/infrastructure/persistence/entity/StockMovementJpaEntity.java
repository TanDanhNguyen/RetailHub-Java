package com.retailhub.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(
        schema = "dbo",
        name = "stock_movements",
        indexes = {
                @Index(name = "IX_stock_movements_product_id", columnList = "product_id"),
                @Index(name = "IX_stock_movements_warehouse_id", columnList = "warehouse_id"),
                @Index(name = "IX_stock_movements_created_at", columnList = "created_at"),
                @Index(name = "IX_stock_movements_occurred_at", columnList = "occurred_at")
        }
)
public class StockMovementJpaEntity extends BaseJpaEntity {

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "movement_type", nullable = false, length = 20)
    private String movementType;

    // Legacy column: must always be positive.
    @Column(name = "quantity", nullable = false)
    private int quantity;

    // Signed quantity delta: source of truth.
    @Column(name = "quantity_change", nullable = false)
    private int quantityChange;

    @Column(name = "quantity_after", nullable = false)
    private int quantityAfter;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected StockMovementJpaEntity() {
    }

    public StockMovementJpaEntity(
            Long productId,
            Long warehouseId,
            String movementType,
            int quantity,
            int quantityChange,
            int quantityAfter,
            String reason,
            Instant occurredAt) {

        this.productId = productId;
        this.warehouseId = warehouseId;
        this.movementType = movementType;
        this.quantity = quantity;
        this.quantityChange = quantityChange;
        this.quantityAfter = quantityAfter;
        this.reason = reason;
        this.occurredAt = occurredAt;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public String getMovementType() {
        return movementType;
    }

    public int getQuantity() {
        return quantity;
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