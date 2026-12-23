
package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Inventory;
import com.retailhub.infrastructure.persistence.entity.InventoryJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public Inventory toDomain(InventoryJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Inventory.reconstitute(
                entity.getId(),
                entity.getProductId(),
                entity.getWarehouseId(),
                entity.getQuantity(),
                entity.getVersion()
        );
    }

    public InventoryJpaEntity toJpaEntity(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        return new InventoryJpaEntity(
                inventory.getProductId(),
                inventory.getWarehouseId(),
                inventory.getQuantity()
        );
    }

    public void updateJpaEntity(
            Inventory inventory,
            InventoryJpaEntity entity
    ) {
        if (inventory == null || entity == null) {
            return;
        }

        entity.updateQuantity(inventory.getQuantity());
    }
}