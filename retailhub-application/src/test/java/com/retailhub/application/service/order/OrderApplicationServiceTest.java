package com.retailhub.application.service.order;

import com.retailhub.application.dto.command.order.AddOrderItemCommand;
import com.retailhub.application.dto.command.order.CreateOrderCommand;
import com.retailhub.application.dto.command.order.RemoveOrderItemCommand;
import com.retailhub.application.mapper.order.OrderApplicationMapper;
import com.retailhub.application.port.output.repository.*;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.domain.enums.StockMovementType;
import com.retailhub.domain.exception.BusinessException;
import com.retailhub.domain.exception.ResourceNotFoundException;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import com.retailhub.domain.order.OrderStatus;
import com.retailhub.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderApplicationServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderApplicationMapper mapper;

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @InjectMocks
    private OrderApplicationService service;

    private Order order;
    private Product product;


    @BeforeEach
    void setUp() {
        order = Order.create(100L, "Test order", "USD");

        product = Product.reconstitute(
                1L, // productId
                1L, // categoryId
                "SKU-001",
                "Test Product",
                "Description",
                Money.of(new BigDecimal("10.00"), "USD"),
                true
        );
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        CreateOrderCommand command =
                new CreateOrderCommand(100L, "Test order", "USD");

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.createOrder(command);

        verify(orderRepository).save(any(Order.class));
        verify(mapper).toResponse(any(Order.class));
    }

    @Test
    void shouldAddItemSuccessfully() {
        AddOrderItemCommand command =
                new AddOrderItemCommand(1L, 1L, 2);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.addItem(command);

        assertEquals(2, order.getItems().get(0).getQuantity());
        assertEquals(
                new BigDecimal("20.00"),
                order.getTotalAmount().amount()
        );

        verify(orderRepository).save(order);
        verify(mapper).toResponse(order);
    }

    @Test
    void shouldThrowWhenOrderDoesNotExist() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.addItem(new AddOrderItemCommand(1L, 1L, 2))
        );

        verifyNoInteractions(productRepository);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenProductDoesNotExist() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.addItem(new AddOrderItemCommand(1L, 1L, 2))
        );

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenProductIsInactive() {
        product.deactivate();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(
                BusinessException.class,
                () -> service.addItem(new AddOrderItemCommand(1L, 1L, 2))
        );

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldRemoveItemSuccessfully() {
        order.addItem(new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("10.00"), "USD"),
                2
        ));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.removeItem(new RemoveOrderItemCommand(1L, 1L));

        assertTrue(order.getItems().isEmpty());
        assertEquals(
                new BigDecimal("0.00"),
                order.getTotalAmount().amount()
        );

        verify(orderRepository).save(order);
        verify(mapper).toResponse(order);
    }

    @Test
    void shouldThrowWhenRemovingItemFromNonDraftOrder() {
        order.addItem(new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("10.00"), "USD"),
                2
        ));
        order.submit();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(
                IllegalStateException.class,
                () -> service.removeItem(new RemoveOrderItemCommand(1L, 1L))
        );

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenAddingDuplicateProduct() {
        order.addItem(new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("10.00"), "USD"),
                1
        ));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addItem(new AddOrderItemCommand(1L, 1L, 2))
        );

        verify(orderRepository, never()).save(any());
    }
    @Test
    void shouldConfirmOrderAndIssueInventorySuccessfully() {
        // Arrange
        order.addItem(new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("10.00"), "USD"),
                2
        ));
        order.submit();

        Warehouse warehouse = Warehouse.reconstitute(
                10L,
                "MAIN",
                "Main Warehouse",
                "HCMC",
                true
        );

        Inventory inventory = Inventory.reconstitute(
                1L,
                1L,
                10L,
                10,
                0L
        );

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(warehouseRepository.findByCode("MAIN"))
                .thenReturn(Optional.of(warehouse));

        when(inventoryRepository.findByProductIdAndWarehouseId(1L, 10L))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        service.confirmOrder(1L);

        // Assert
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(8, inventory.getQuantity());

        verify(inventoryRepository).save(inventory);

        verify(stockMovementRepository).save(argThat(movement ->
                movement.getProductId().equals(1L)
                        && movement.getWarehouseId().equals(10L)
                        && movement.getType() == StockMovementType.OUT
                        && movement.getQuantityChange() == -2
                        && movement.getQuantityAfter() == 8
        ));

        verify(orderRepository).save(order);
        verify(mapper).toResponse(order);
    }
    @Test
    void shouldThrowWhenMainWarehouseDoesNotExist() {
        order.addItem(new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("10.00"), "USD"),
                2
        ));
        order.submit();

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(warehouseRepository.findByCode("MAIN"))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> service.confirmOrder(1L)
        );

        verifyNoInteractions(inventoryRepository);
        verifyNoInteractions(stockMovementRepository);
        verify(orderRepository, never()).save(any());
    }
    @Test
    void shouldThrowWhenMainWarehouseIsInactive() {
        order.addItem(new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("10.00"), "USD"),
                2
        ));
        order.submit();

        Warehouse warehouse = Warehouse.reconstitute(
                10L,
                "MAIN",
                "Main Warehouse",
                "HCMC",
                false
        );

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(warehouseRepository.findByCode("MAIN"))
                .thenReturn(Optional.of(warehouse));

        assertThrows(
                BusinessException.class,
                () -> service.confirmOrder(1L)
        );

        verifyNoInteractions(inventoryRepository);
        verifyNoInteractions(stockMovementRepository);
        verify(orderRepository, never()).save(any());
    }
    @Test
    void shouldThrowWhenInventoryDoesNotExist() {
        order.addItem(new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("10.00"), "USD"),
                2
        ));
        order.submit();

        Warehouse warehouse = Warehouse.reconstitute(
                10L,
                "MAIN",
                "Main Warehouse",
                "HCMC",
                true
        );

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(warehouseRepository.findByCode("MAIN"))
                .thenReturn(Optional.of(warehouse));

        when(inventoryRepository.findByProductIdAndWarehouseId(1L, 10L))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> service.confirmOrder(1L)
        );

        verify(inventoryRepository, never()).save(any());
        verifyNoInteractions(stockMovementRepository);
        verify(orderRepository, never()).save(any());
    }
    @Test
    void shouldThrowWhenInventoryQuantityIsInsufficient() {
        order.addItem(new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("10.00"), "USD"),
                5
        ));
        order.submit();

        Warehouse warehouse = Warehouse.reconstitute(
                10L,
                "MAIN",
                "Main Warehouse",
                "HCMC",
                true
        );

        Inventory inventory = Inventory.reconstitute(
                1L,
                1L,
                10L,
                2,
                0L
        );

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(warehouseRepository.findByCode("MAIN"))
                .thenReturn(Optional.of(warehouse));

        when(inventoryRepository.findByProductIdAndWarehouseId(1L, 10L))
                .thenReturn(Optional.of(inventory));

        assertThrows(
                BusinessException.class,
                () -> service.confirmOrder(1L)
        );

        assertEquals(2, inventory.getQuantity());

        verify(inventoryRepository, never()).save(any());
        verifyNoInteractions(stockMovementRepository);
        verify(orderRepository, never()).save(any());
    }
}