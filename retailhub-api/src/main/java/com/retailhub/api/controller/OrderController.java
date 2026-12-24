package com.retailhub.api.controller;

import com.retailhub.api.dto.request.order.AddOrderItemApiRequest;
import com.retailhub.api.dto.request.order.CreateOrderApiRequest;
import com.retailhub.api.response.ApiResponse;
import com.retailhub.application.dto.command.order.AddOrderItemCommand;
import com.retailhub.application.dto.command.order.CreateOrderCommand;
import com.retailhub.application.dto.command.order.RemoveOrderItemCommand;
import com.retailhub.application.dto.response.order.OrderResponse;
import com.retailhub.application.port.input.order.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Order management APIs")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final AddOrderItemUseCase addOrderItemUseCase;
    private final RemoveOrderItemUseCase removeOrderItemUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final GetCustomerOrdersUseCase getCustomerOrdersUseCase;
    private final ConfirmOrderUseCase confirmOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;

    public OrderController(
            CreateOrderUseCase createOrderUseCase,
            AddOrderItemUseCase addOrderItemUseCase,
            RemoveOrderItemUseCase removeOrderItemUseCase,
            GetOrderUseCase getOrderUseCase,
            GetCustomerOrdersUseCase getCustomerOrdersUseCase,
            ConfirmOrderUseCase confirmOrderUseCase,
            CancelOrderUseCase cancelOrderUseCase
    ) {
        this.createOrderUseCase = createOrderUseCase;
        this.addOrderItemUseCase = addOrderItemUseCase;
        this.removeOrderItemUseCase = removeOrderItemUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.getCustomerOrdersUseCase = getCustomerOrdersUseCase;
        this.confirmOrderUseCase = confirmOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
    }

    @PostMapping
    @Operation(summary = "Create a new order")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderApiRequest request
    ) {
        OrderResponse response = createOrderUseCase.createOrder(
                new CreateOrderCommand(
                        request.customerId(),
                        request.notes(),
                        request.currencyCode()
                )
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Order created successfully", response)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<ApiResponse<OrderResponse>> getById(
            @Parameter(description = "Order ID", example = "1")
            @PathVariable("id") Long id
    ) {
        OrderResponse response = getOrderUseCase.getOrder(id);

        return ResponseEntity.ok(
                ApiResponse.success("Order retrieved successfully", response)
        );
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get orders by customer ID")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getByCustomerId(
            @Parameter(description = "Customer ID", example = "100")
            @PathVariable("customerId") Long customerId
    ) {
        List<OrderResponse> response =
                getCustomerOrdersUseCase.getCustomerOrders(customerId);

        return ResponseEntity.ok(
                ApiResponse.success("Customer orders retrieved successfully", response)
        );
    }

    @PostMapping("/{id}/items")
    @Operation(summary = "Add product to order")
    public ResponseEntity<ApiResponse<OrderResponse>> addItem(
            @PathVariable("id") Long id,
            @Valid @RequestBody AddOrderItemApiRequest request
    ) {
        OrderResponse response = addOrderItemUseCase.addItem(
                new AddOrderItemCommand(
                        id,
                        request.productId(),
                        request.quantity()
                )
        );

        return ResponseEntity.ok(
                ApiResponse.success("Order item added successfully", response)
        );
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Confirm order and issue inventory")
    public ResponseEntity<ApiResponse<OrderResponse>> confirmOrder(
            @Parameter(description = "Order ID", example = "1")
            @PathVariable("id") Long id
    ) {
        OrderResponse response = confirmOrderUseCase.confirmOrder(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order confirmed successfully",
                        response
                )
        );
    }

    @DeleteMapping("/{id}/items/{productId}")
    @Operation(summary = "Remove product from order")
    public ResponseEntity<ApiResponse<OrderResponse>> removeItem(
            @PathVariable("id") Long id,
            @PathVariable("productId") Long productId
    ) {
        OrderResponse response = removeOrderItemUseCase.removeItem(
                new RemoveOrderItemCommand(id, productId)
        );

        return ResponseEntity.ok(
                ApiResponse.success("Order item removed successfully", response)
        );
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable("id") Long id
    ) {
        OrderResponse response = cancelOrderUseCase.cancelOrder(id);

        return ResponseEntity.ok(
                ApiResponse.success("Order item cancel successfully",response)
        );
    }
}