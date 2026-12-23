package com.retailhub.application.port.output.repository;

import com.retailhub.domain.entity.StockMovement;

import java.util.List;
import java.util.Optional;

public interface StockMovementRepository {

    StockMovement save(StockMovement stockMovement);

    Optional<StockMovement> findById(Long id);

    List<StockMovement> findByProductId(Long productId);

    List<StockMovement> findByWarehouseId(Long warehouseId);
}