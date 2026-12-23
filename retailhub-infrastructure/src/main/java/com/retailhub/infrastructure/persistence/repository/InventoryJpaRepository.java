package com.retailhub.infrastructure.persistence.repository;

import com.retailhub.infrastructure.persistence.entity.InventoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryJpaRepository
        extends JpaRepository<InventoryJpaEntity, Long> {

    Optional<InventoryJpaEntity> findByProductIdAndWarehouseId(
            Long productId,
            Long warehouseId
    );

    boolean existsByProductIdAndWarehouseId(
            Long productId,
            Long warehouseId
    );
}
