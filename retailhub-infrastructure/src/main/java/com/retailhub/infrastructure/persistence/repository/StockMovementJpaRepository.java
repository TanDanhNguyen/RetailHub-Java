package com.retailhub.infrastructure.persistence.repository;

import com.retailhub.infrastructure.persistence.entity.StockMovementJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementJpaRepository
        extends JpaRepository<StockMovementJpaEntity, Long> {

    List<StockMovementJpaEntity> findAllByProductIdOrderByOccurredAtDesc(Long productId);

    List<StockMovementJpaEntity> findAllByWarehouseIdOrderByOccurredAtDesc(Long warehouseId);
}