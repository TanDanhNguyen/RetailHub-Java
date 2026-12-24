package com.retailhub.infrastructure.persistence.entity.order;

import com.retailhub.infrastructure.persistence.entity.BaseJpaEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(
        name = "order_items",
        schema = "dbo",
        indexes = {
                @Index(name = "IX_order_items_order_id", columnList = "order_id"),
                @Index(name = "IX_order_items_product_id", columnList = "product_id")
        }
)
public class OrderItemJpaEntity extends BaseJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderJpaEntity order;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "sku", nullable = false, length = 100)
    private String sku;

    @Column(name = "product_name", nullable = false, length = 255)
    private String productName;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal unitPrice;

    @Column(
            name = "currency_code",
            nullable = false,
            length = 3,
            columnDefinition = "char(3)"
    )
    private String currencyCode;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    protected OrderItemJpaEntity() {
    }

    public OrderItemJpaEntity(
            Long productId,
            String sku,
            String productName,
            BigDecimal unitPrice,
            String currencyCode,
            int quantity
    ) {
        this.productId = productId;
        this.sku = sku;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.currencyCode = currencyCode;
        this.quantity = quantity;
    }

    void setOrder(OrderJpaEntity order) {
        this.order = order;
    }

    public OrderJpaEntity getOrder() {
        return order;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public int getQuantity() {
        return quantity;
    }

    public void update(
            Long productId,
            String sku,
            String productName,
            BigDecimal unitPrice,
            String currencyCode,
            int quantity
    ) {
        this.productId = productId;
        this.sku = sku;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.currencyCode = currencyCode;
        this.quantity = quantity;
    }
}