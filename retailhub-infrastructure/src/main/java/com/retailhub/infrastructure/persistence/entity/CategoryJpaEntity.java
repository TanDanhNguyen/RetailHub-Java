
package com.retailhub.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories", schema = "dbo")
public class CategoryJpaEntity extends BaseJpaEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    protected CategoryJpaEntity() {
    }

    public CategoryJpaEntity(
            String name,
            String description,
            boolean active
    ) {
        this.name = name;
        this.description = description;
        this.active = active;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }

    public void update(
            String name,
            String description,
            boolean active
    ) {
        this.name = name;
        this.description = description;
        this.active = active;
    }
}
