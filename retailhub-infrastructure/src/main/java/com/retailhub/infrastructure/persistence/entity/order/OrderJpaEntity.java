package com.retailhub.infrastructure.persistence.entity.order;

import com.retailhub.infrastructure.persistence.entity.BaseJpaEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "orders",
        schema = "dbo",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "UQ_orders_order_number",
                        columnNames = "order_number"
                )
        },
        indexes = {
                @Index(name = "IX_orders_customer_id", columnList = "customer_id"),
                @Index(name = "IX_orders_status", columnList = "status"),
                @Index(name = "IX_orders_created_at", columnList = "created_at")
        }
)
public class OrderJpaEntity extends BaseJpaEntity {

    @Column(name = "order_number", nullable = false, length = 50)
    private String orderNumber;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalAmount;

    @Column(
            name = "currency_code",
            nullable = false,
            length = 3,
            columnDefinition = "char(3)"
    )
    private String currencyCode;

    @Column(name = "notes", length = 1000)
    private String notes;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItemJpaEntity> items = new ArrayList<>();

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected OrderJpaEntity() {
    }

    public OrderJpaEntity(
            String orderNumber,
            Long customerId,
            String status,
            BigDecimal totalAmount,
            String currencyCode,
            String notes
    ) {
        this.orderNumber = orderNumber;
        this.customerId = customerId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.currencyCode = currencyCode;
        this.notes = notes;
    }

    public void addItem(OrderItemJpaEntity item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(OrderItemJpaEntity item) {
        items.remove(item);
    }

    public void update(
            String status,
            BigDecimal totalAmount,
            String currencyCode,
            String notes
    ) {
        this.status = status;
        this.totalAmount = totalAmount;
        this.currencyCode = currencyCode;
        this.notes = notes;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getNotes() {
        return notes;
    }

    public List<OrderItemJpaEntity> getItems() {
        return items;
    }

    public Long getVersion() {
        return version;
    }
}