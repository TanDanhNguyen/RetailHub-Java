package com.retailhub.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "warehouses", schema = "dbo")
public class WarehouseJpaEntity extends BaseJpaEntity {

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    protected WarehouseJpaEntity() {
    }

    public WarehouseJpaEntity(
            String code,
            String name,
            String address,
            boolean active
    ) {
        this.code = code;
        this.name = name;
        this.address = address;
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public boolean isActive() {
        return active;
    }

    public void update(
            String name,
            String address,
            boolean active
    ) {
        this.name = name;
        this.address = address;
        this.active = active;
    }
}