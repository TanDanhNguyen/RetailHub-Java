package com.retailhub.application.service.inventory;

import com.retailhub.application.dto.inventory.InventoryResponse;
import com.retailhub.application.dto.inventory.StockMovementResponse;
import com.retailhub.application.port.output.repository.InventoryRepository;
import com.retailhub.application.port.output.repository.StockMovementRepository;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.StockMovement;
import com.retailhub.domain.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InventoryApplicationService {

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;

    public InventoryApplicationService(
            InventoryRepository inventoryRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.inventoryRepository = inventoryRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    public InventoryResponse getInventoryById(Long id) {
        validateId(id);

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found: " + id
                ));

        return toInventoryResponse(inventory);
    }

    public InventoryResponse getInventoryByProductAndWarehouse(
            Long productId,
            Long warehouseId
    ) {
        validateId(productId);
        validateId(warehouseId);

        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product: "
                                + productId
                                + " and warehouse: "
                                + warehouseId
                ));

        return toInventoryResponse(inventory);
    }

    public StockMovementResponse getStockMovementById(Long id) {
        validateId(id);

        StockMovement movement = stockMovementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stock movement not found: " + id
                ));

        return toStockMovementResponse(movement);
    }

    public List<StockMovementResponse> getStockMovementsByProductId(
            Long productId
    ) {
        validateId(productId);

        return stockMovementRepository.findByProductId(productId)
                .stream()
                .map(this::toStockMovementResponse)
                .toList();
    }

    public List<StockMovementResponse> getStockMovementsByWarehouseId(
            Long warehouseId
    ) {
        validateId(warehouseId);

        return stockMovementRepository.findByWarehouseId(warehouseId)
                .stream()
                .map(this::toStockMovementResponse)
                .toList();
    }

    private InventoryResponse toInventoryResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getProductId(),
                inventory.getWarehouseId(),
                inventory.getQuantity()
        );
    }

    private StockMovementResponse toStockMovementResponse(
            StockMovement movement
    ) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getProductId(),
                movement.getWarehouseId(),
                movement.getType().name(),
                movement.getQuantityChange(),
                movement.getQuantityAfter(),
                movement.getReason(),
                movement.getOccurredAt()
        );
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID must be greater than zero"
            );
        }
    }
}