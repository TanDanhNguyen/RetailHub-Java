package com.retailhub.application.service.order;

import com.retailhub.application.dto.command.order.AddOrderItemCommand;
import com.retailhub.application.dto.command.order.CreateOrderCommand;
import com.retailhub.application.dto.command.order.RemoveOrderItemCommand;
import com.retailhub.application.dto.response.order.OrderResponse;
import com.retailhub.application.mapper.order.OrderApplicationMapper;
import com.retailhub.application.port.input.order.*;
import com.retailhub.application.port.output.repository.*;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.StockMovement;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.domain.enums.StockMovementType;
import com.retailhub.domain.exception.BusinessException;
import com.retailhub.domain.exception.ResourceNotFoundException;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import com.retailhub.domain.order.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class OrderApplicationService implements
        CreateOrderUseCase,
        AddOrderItemUseCase,
        RemoveOrderItemUseCase,
        GetOrderUseCase,
        GetCustomerOrdersUseCase,
        ConfirmOrderUseCase,
        CancelOrderUseCase{

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderApplicationMapper mapper;
    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;

    public OrderApplicationService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            OrderApplicationMapper mapper,
            WarehouseRepository warehouseRepository,
            InventoryRepository inventoryRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.mapper = mapper;
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderCommand command) {
        Order order = Order.create(
                command.customerId(),
                command.notes(),
                command.currencyCode()
        );

        Order savedOrder = orderRepository.save(order);

        return mapper.toResponse(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponse addItem(AddOrderItemCommand command) {
        Order order = findOrder(command.orderId());

        Product product = productRepository.findById(command.productId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + command.productId()
                ));

        if (!product.isActive()) {
            throw new BusinessException(
                    "Cannot add an inactive product to an order"
            );
        }

        OrderItem item = new OrderItem(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getPrice(),
                command.quantity()
        );

        order.addItem(item);

        Order savedOrder = orderRepository.save(order);

        return mapper.toResponse(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponse removeItem(RemoveOrderItemCommand command) {
        Order order = findOrder(command.orderId());

        order.removeItem(command.productId());

        Order savedOrder = orderRepository.save(order);

        return mapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        Order order = findOrder(orderId);
        return mapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(Long customerId) {
        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
    @Override
    @Transactional
    public OrderResponse confirmOrder(Long orderId) {
        Order order = findOrder(orderId);

        // Validate order state before changing inventory.
        order.confirm();

        Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                .orElseThrow(() -> new BusinessException(
                        "Default warehouse MAIN was not found"
                ));

        if (!warehouse.isActive()) {
            throw new BusinessException(
                    "Default warehouse MAIN is inactive"
            );
        }

        for (OrderItem item : getItemsInStableOrder(order)) {
            Inventory inventory = inventoryRepository
                    .findByProductIdAndWarehouseId(
                            item.getProductId(),
                            warehouse.getId()
                    )
                    .orElseThrow(() -> new BusinessException(
                            "Insufficient inventory for product: "
                                    + item.getProductId()
                    ));

            try {
                inventory.issue(item.getQuantity());
            } catch (IllegalArgumentException exception) {
                throw new BusinessException(
                        "Insufficient inventory for product: "
                                + item.getProductId()
                );
            }

            Inventory savedInventory = inventoryRepository.save(inventory);

            StockMovement movement = StockMovement.create(
                    item.getProductId(),
                    warehouse.getId(),
                    StockMovementType.OUT,
                    -item.getQuantity(),
                    savedInventory.getQuantity(),
                    "Order confirmation: " + order.getOrderNumber()
            );

            stockMovementRepository.save(movement);
        }

        Order savedOrder = orderRepository.save(order);

        return mapper.toResponse(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = findOrder(orderId);

        OrderStatus currentStatus = order.getStatus();

        order.cancel();

        if (currentStatus == OrderStatus.CONFIRMED
                || currentStatus == OrderStatus.PROCESSING) {

            Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                    .orElseThrow(() ->
                            new BusinessException("Main warehouse not found"));

            if (!warehouse.isActive()) {
                throw new BusinessException("Main warehouse is inactive");
            }

            for (OrderItem item : getItemsInStableOrder(order)) {
                Inventory inventory = inventoryRepository
                        .findByProductIdAndWarehouseId(
                                item.getProductId(),
                                warehouse.getId()
                        )
                        .orElseThrow(() ->
                                new BusinessException(
                                        "Inventory not found for product: "
                                                + item.getProductId()
                                ));

                inventory.receive(item.getQuantity());

                Inventory savedInventory = inventoryRepository.save(inventory);

                StockMovement movement = StockMovement.create(
                        item.getProductId(),
                        warehouse.getId(),
                        StockMovementType.IN,
                        item.getQuantity(),
                        savedInventory.getQuantity(),
                        "Order cancellation: " + order.getOrderNumber()
                );

                stockMovementRepository.save(movement);
            }
        }

        Order savedOrder = orderRepository.save(order);
        return mapper.toResponse(savedOrder);
    }


    private List<OrderItem> getItemsInStableOrder(Order order) {
        return order.getItems()
                .stream()
                .sorted(Comparator.comparing(OrderItem::getProductId))
                .toList();
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId
                ));
    }
}