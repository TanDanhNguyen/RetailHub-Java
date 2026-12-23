package com.retailhub.application.service.order;

import com.retailhub.application.dto.command.order.AddOrderItemCommand;
import com.retailhub.application.dto.command.order.CreateOrderCommand;
import com.retailhub.application.dto.command.order.RemoveOrderItemCommand;
import com.retailhub.application.dto.response.order.OrderResponse;
import com.retailhub.application.mapper.order.OrderApplicationMapper;
import com.retailhub.application.port.input.order.*;
import com.retailhub.application.port.output.repository.OrderRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.exception.BusinessException;
import com.retailhub.domain.exception.ResourceNotFoundException;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderApplicationService implements
        CreateOrderUseCase,
        AddOrderItemUseCase,
        RemoveOrderItemUseCase,
        GetOrderUseCase,
        GetCustomerOrdersUseCase {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderApplicationMapper mapper;

    public OrderApplicationService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            OrderApplicationMapper mapper
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.mapper = mapper;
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


    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId
                ));
    }
}