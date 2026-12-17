package com.retailhub.domain.entity;

import java.util.Objects;

public abstract class BaseEntity {

    private Long id;

    protected BaseEntity() {
    }

    protected BaseEntity(Long id) {
        setId(id);
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Entity ID must be greater than zero");
        }

        this.id = id;
    }

    public boolean isPersisted() {
        return id != null;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        BaseEntity that = (BaseEntity) object;

        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
