
package com.retailhub.application.port.output.repository;

import com.retailhub.domain.entity.Inventory;

import java.util.Optional;

public interface InventoryRepository {

    Inventory save(Inventory inventory);

    Optional<Inventory> findById(Long id);

    Optional<Inventory> findByProductIdAndWarehouseId(
            Long productId,
            Long warehouseId
    );

    boolean existsByProductIdAndWarehouseId(
            Long productId,
            Long warehouseId
    );
}
