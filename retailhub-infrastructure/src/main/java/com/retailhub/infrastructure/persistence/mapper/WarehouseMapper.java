package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Warehouse;
import com.retailhub.infrastructure.persistence.entity.WarehouseJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class WarehouseMapper {

    public Warehouse toDomain(WarehouseJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Warehouse.reconstitute(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getAddress(),
                entity.isActive()
        );
    }

    public WarehouseJpaEntity toJpaEntity(Warehouse warehouse) {
        if (warehouse == null) {
            return null;
        }

        return new WarehouseJpaEntity(
                warehouse.getCode(),
                warehouse.getName(),
                warehouse.getAddress(),
                warehouse.isActive()
        );
    }

    public void updateJpaEntity(
            Warehouse warehouse,
            WarehouseJpaEntity entity
    ) {
        if (warehouse == null || entity == null) {
            throw new IllegalArgumentException(
                    "Warehouse and JPA entity must not be null"
            );
        }

        // Warehouse code is immutable after creation.
        entity.update(
                warehouse.getName(),
                warehouse.getAddress(),
                warehouse.isActive()
        );
    }
}