package com.retailhub.api.controller;

import com.retailhub.api.dto.request.inventory.AdjustStockApiRequest;
import com.retailhub.api.dto.request.inventory.IssueStockApiRequest;
import com.retailhub.api.dto.request.inventory.ReceiveStockApiRequest;
import com.retailhub.api.response.ApiResponse;
import com.retailhub.application.dto.inventory.AdjustStockCommand;
import com.retailhub.application.dto.inventory.IssueStockCommand;
import com.retailhub.application.dto.inventory.ReceiveStockCommand;
import com.retailhub.application.dto.inventory.StockMovementResponse;
import com.retailhub.application.service.inventory.InventoryApplicationService;
import com.retailhub.application.service.inventory.StockMovementService;
import com.retailhub.application.dto.inventory.StockMovementResult;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/stock-movements")
@Tag(
        name = "Stock Movements",
        description = "Stock receiving, issuing, adjustment and history APIs"
)
public class StockMovementController {

    private final StockMovementService stockMovementService;
    private final InventoryApplicationService inventoryService;

    public StockMovementController(
            StockMovementService stockMovementService,
            InventoryApplicationService inventoryService
    ) {
        this.stockMovementService = stockMovementService;
        this.inventoryService = inventoryService;
    }

    @PostMapping("/receive")
    @Operation(summary = "Receive stock")
    public ResponseEntity<ApiResponse<StockMovementResponse>> receive(
            @Valid @RequestBody ReceiveStockApiRequest request
    ) {
        StockMovementResult result = stockMovementService.receive(
                new ReceiveStockCommand(
                        request.productId(),
                        request.warehouseId(),
                        request.quantity(),
                        request.reason()
                )
        );

        StockMovementResponse response = toResponse(result);

        return ResponseEntity
                .created(URI.create("/api/v1/stock-movements/" + result.movementId()))
                .body(ApiResponse.success(
                        "Stock received successfully",
                        response
                ));
    }

    @PostMapping("/issue")
    @Operation(summary = "Issue stock")
    public ResponseEntity<ApiResponse<StockMovementResponse>> issue(
            @Valid @RequestBody IssueStockApiRequest request
    ) {
        StockMovementResult result = stockMovementService.issue(
                new IssueStockCommand(
                        request.productId(),
                        request.warehouseId(),
                        request.quantity(),
                        request.reason()
                )
        );

        StockMovementResponse response = toResponse(result);

        return ResponseEntity
                .created(URI.create("/api/v1/stock-movements/" + result.movementId()))
                .body(ApiResponse.success(
                        "Stock issued successfully",
                        response
                ));
    }

    @PostMapping("/adjust")
    @Operation(summary = "Adjust stock")
    public ResponseEntity<ApiResponse<StockMovementResponse>> adjust(
            @Valid @RequestBody AdjustStockApiRequest request
    ) {
        StockMovementResult result = stockMovementService.adjust(
                new AdjustStockCommand(
                        request.productId(),
                        request.warehouseId(),
                        request.quantityChange(),
                        request.reason()
                )
        );

        StockMovementResponse response = toResponse(result);

        return ResponseEntity
                .created(URI.create("/api/v1/stock-movements/" + result.movementId()))
                .body(ApiResponse.success(
                        "Stock adjusted successfully",
                        response
                ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock movement by ID")
    public ResponseEntity<ApiResponse<StockMovementResponse>> getById(
            @Parameter(description = "Stock movement ID", example = "1")
            @PathVariable("id") Long id
    ) {
        StockMovementResponse response =
                inventoryService.getStockMovementById(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Stock movement retrieved successfully",
                        response
                )
        );
    }

    @GetMapping
    @Operation(summary = "Get stock movement history")
    public ResponseEntity<ApiResponse<List<StockMovementResponse>>> getHistory(
            @Parameter(description = "Product ID")
            @RequestParam(name = "productId",required = false) Long productId,

            @Parameter(description = "Warehouse ID")
            @RequestParam(name = "warehouseId", required = false) Long warehouseId
    ) {
        if ((productId == null && warehouseId == null)
                || (productId != null && warehouseId != null)) {
            throw new IllegalArgumentException(
                    "Provide exactly one of productId or warehouseId"
            );
        }

        List<StockMovementResponse> response;

        if (productId != null) {
            response = inventoryService
                    .getStockMovementsByProductId(productId);
        } else {
            response = inventoryService
                    .getStockMovementsByWarehouseId(warehouseId);
        }

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Stock movement history retrieved successfully",
                        response
                )
        );
    }

    private StockMovementResponse toResponse(StockMovementResult result) {
        return new StockMovementResponse(
                result.movementId(),
                result.productId(),
                result.warehouseId(),
                result.type().name(),
                result.quantityChange(),
                result.quantityAfter(),
                result.reason(),
                result.occurredAt()
        );
    }
}