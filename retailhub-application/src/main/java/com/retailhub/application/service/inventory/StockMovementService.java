package com.retailhub.application.service.inventory;

import com.retailhub.application.dto.inventory.AdjustStockCommand;
import com.retailhub.application.dto.inventory.IssueStockCommand;
import com.retailhub.application.dto.inventory.ReceiveStockCommand;
import com.retailhub.application.dto.inventory.StockMovementResult;
import com.retailhub.application.port.input.inventory.AdjustStockUseCase;
import com.retailhub.application.port.input.inventory.IssueStockUseCase;
import com.retailhub.application.port.input.inventory.ReceiveStockUseCase;
import com.retailhub.application.port.output.repository.InventoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.StockMovementRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.StockMovement;
import com.retailhub.domain.enums.StockMovementType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StockMovementService implements
        ReceiveStockUseCase,
        IssueStockUseCase,
        AdjustStockUseCase {

    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;

    public StockMovementService(
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository,
            InventoryRepository inventoryRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Override
    @Transactional
    public StockMovementResult receive(ReceiveStockCommand command) {
        validateCommand(command.productId(), command.warehouseId());

        if (command.quantity() <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Inventory inventory = findOrCreateInventoryForReceiving(
                command.productId(),
                command.warehouseId()
        );

        inventory.receive(command.quantity());

        return saveMovement(
                inventory,
                StockMovementType.IN,
                command.quantity(),
                command.reason()
        );
    }

    @Override
    @Transactional
    public StockMovementResult issue(IssueStockCommand command) {
        validateCommand(command.productId(), command.warehouseId());

        if (command.quantity() <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(
                        command.productId(),
                        command.warehouseId()
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found"
                ));

        inventory.issue(command.quantity());

        return saveMovement(
                inventory,
                StockMovementType.OUT,
                -command.quantity(),
                command.reason()
        );
    }

    @Override
    @Transactional
    public StockMovementResult adjust(AdjustStockCommand command) {
        validateCommand(command.productId(), command.warehouseId());

        if (command.quantityChange() == 0) {
            throw new IllegalArgumentException(
                    "Quantity change must not be zero"
            );
        }

        Inventory inventory;

        if (command.quantityChange() > 0) {
            inventory = findOrCreateInventoryForReceiving(
                    command.productId(),
                    command.warehouseId()
            );
        } else {
            inventory = inventoryRepository
                    .findByProductIdAndWarehouseId(
                            command.productId(),
                            command.warehouseId()
                    )
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Inventory not found"
                    ));
        }

        inventory.adjust(command.quantityChange());

        return saveMovement(
                inventory,
                StockMovementType.ADJUSTMENT,
                command.quantityChange(),
                command.reason()
        );
    }

    private void validateCommand(Long productId, Long warehouseId) {

        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "Product ID must be greater than zero"
            );
        }

        if (warehouseId == null || warehouseId <= 0) {
            throw new IllegalArgumentException(
                    "Warehouse ID must be greater than zero"
            );
        }

        var product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found: " + productId
                ));

        if (!product.isActive()) {
            throw new IllegalArgumentException(
                    "Product is inactive: " + productId
            );
        }

        var warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Warehouse not found: " + warehouseId
                ));

        if (!warehouse.isActive()) {
            throw new IllegalArgumentException(
                    "Warehouse is inactive: " + warehouseId
            );
        }
    }

    private Inventory findOrCreateInventoryForReceiving(
            Long productId,
            Long warehouseId
    ) {
        return inventoryRepository
                .findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseGet(() -> new Inventory(productId, warehouseId, 0));
    }

    private StockMovementResult saveMovement(
            Inventory inventory,
            StockMovementType type,
            int quantityChange,
            String reason
    ) {
        // Both persistence operations participate in this service transaction.
        Inventory savedInventory = inventoryRepository.save(inventory);

        StockMovement movement = StockMovement.create(
                savedInventory.getProductId(),
                savedInventory.getWarehouseId(),
                type,
                quantityChange,
                savedInventory.getQuantity(),
                reason
        );

        StockMovement savedMovement =
                stockMovementRepository.save(movement);

        return new StockMovementResult(
                savedMovement.getId(),
                savedMovement.getProductId(),
                savedMovement.getWarehouseId(),
                savedMovement.getType(),
                savedMovement.getQuantityChange(),
                savedMovement.getQuantityAfter(),
                savedMovement.getReason(),
                savedMovement.getOccurredAt()
        );
    }
}