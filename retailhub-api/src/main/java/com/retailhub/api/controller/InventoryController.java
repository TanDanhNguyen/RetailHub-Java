package com.retailhub.api.controller;

import com.retailhub.api.response.ApiResponse;
import com.retailhub.application.dto.inventory.InventoryResponse;
import com.retailhub.application.service.inventory.InventoryApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Inventory", description = "Inventory management APIs")
public class InventoryController {

    private final InventoryApplicationService inventoryService;

    public InventoryController(
            InventoryApplicationService inventoryService
    ) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get inventory by ID",
            description = "Retrieves inventory details by inventory ID"
    )
    public ResponseEntity<ApiResponse<InventoryResponse>> getById(
            @Parameter(description = "Inventory ID", example = "1")
            @PathVariable("id") Long id
    ) {
        InventoryResponse response = inventoryService.getInventoryById(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Inventory retrieved successfully",
                        response
                )
        );
    }

    @GetMapping
    @Operation(
            summary = "Get inventory by product and warehouse",
            description = "Retrieves inventory for a specific product in a warehouse"
    )
    public ResponseEntity<ApiResponse<InventoryResponse>> getByProductAndWarehouse(
            @Parameter(description = "Product ID", example = "1")
            @RequestParam(name = "productId") Long productId,

            @Parameter(description = "Warehouse ID", example = "1")
            @RequestParam(name = "warehouseId") Long warehouseId
    ) {
        InventoryResponse response =
                inventoryService.getInventoryByProductAndWarehouse(
                        productId,
                        warehouseId
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Inventory retrieved successfully",
                        response
                )
        );
    }
}