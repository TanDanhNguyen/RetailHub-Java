package com.retailhub.api.order;

import com.retailhub.api.RetailHubApplication;
import com.retailhub.application.port.output.repository.*;
import com.retailhub.domain.entity.*;
import com.retailhub.domain.enums.StockMovementType;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import com.retailhub.domain.order.OrderStatus;
import com.retailhub.domain.valueobject.Money;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;


import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import java.util.Optional;
import java.util.concurrent.Future;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;

import static org.mockito.Mockito.doAnswer;

@SpringBootTest(classes = RetailHubApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(
        username = "order-test-user",
        roles = "MANAGER"
)
class OrderApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @MockitoSpyBean
    private InventoryRepository inventoryRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @MockitoSpyBean
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void shouldCreateOrderSuccessfully() throws Exception {
        Long customerId = uniqueCustomerId();

        String request = """
                {
                    "customerId": %d,
                    "notes": "Order integration test",
                    "currencyCode": "USD"
                }
                """.formatted(customerId);

        MvcResult result = mockMvc.perform(
                        post("/api/v1/orders")
                                .with(user("order-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.customerId").value(customerId))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.totalAmount").value(0))
                .andReturn();

        Order savedOrder = findOrderByCustomerId(customerId);

        assertThat(savedOrder.getId()).isNotNull();
        assertThat(savedOrder.getStatus().name()).isEqualTo("DRAFT");
        assertThat(savedOrder.getTotalAmount().amount())
                .isEqualByComparingTo("0.00");

        assertThat(result.getResponse().getContentAsString())
                .contains("Order created successfully");
    }

    @Test
    void shouldGetOrderByIdSuccessfully() throws Exception {
        Long customerId = uniqueCustomerId();
        Order order = createOrder(customerId);

        mockMvc.perform(
                        get("/api/v1/orders/{id}", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(order.getId()))
                .andExpect(jsonPath("$.data.customerId").value(customerId))
                .andExpect(jsonPath("$.data.status").value("DRAFT"));
    }

    @Test
    void shouldGetOrdersByCustomerIdSuccessfully() throws Exception {
        Long customerId = uniqueCustomerId();
        Order order = createOrder(customerId);

        mockMvc.perform(
                        get("/api/v1/orders/customer/{customerId}", customerId)
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(order.getId()))
                .andExpect(jsonPath("$.data[0].customerId").value(customerId));
    }

    @Test
    void shouldAddItemToOrderSuccessfully() throws Exception {
        Long customerId = uniqueCustomerId();
        Order order = createOrder(customerId);
        Product product = createProduct();

        String request = """
                {
                    "productId": %d,
                    "quantity": 2
                }
                """.formatted(product.getId());

        mockMvc.perform(
                        post("/api/v1/orders/{id}/items", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(order.getId()))
                .andExpect(jsonPath("$.data.items.length()").value(1))
                .andExpect(jsonPath("$.data.items[0].productId")
                        .value(product.getId()))
                .andExpect(jsonPath("$.data.items[0].quantity").value(2))
                .andExpect(jsonPath("$.data.totalAmount").value(200.00));

        Order updatedOrder = orderRepository.findById(order.getId())
                .orElseThrow();

        assertThat(updatedOrder.getItems()).hasSize(1);
        assertThat(updatedOrder.getItems().get(0).getProductId())
                .isEqualTo(product.getId());
        assertThat(updatedOrder.getItems().get(0).getSku())
                .isEqualTo(product.getSku());
        assertThat(updatedOrder.getItems().get(0).getProductName())
                .isEqualTo(product.getName());
        assertThat(updatedOrder.getItems().get(0).getQuantity())
                .isEqualTo(2);
        assertThat(updatedOrder.getTotalAmount().amount())
                .isEqualByComparingTo("200.00");
    }

    @Test
    void shouldRemoveItemFromOrderSuccessfully() throws Exception {
        Long customerId = uniqueCustomerId();
        Order order = createOrder(customerId);
        Product product = createProduct();

        // Add product before removing it.
        order.addItem(new com.retailhub.domain.order.OrderItem(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getPrice(),
                2
        ));

        orderRepository.save(order);

        mockMvc.perform(
                        delete(
                                "/api/v1/orders/{id}/items/{productId}",
                                order.getId(),
                                product.getId()
                        )
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(order.getId()))
                .andExpect(jsonPath("$.data.items.length()").value(0))
                .andExpect(jsonPath("$.data.totalAmount").value(0));

        Order updatedOrder = orderRepository.findById(order.getId())
                .orElseThrow();

        assertThat(updatedOrder.getItems()).isEmpty();
        assertThat(updatedOrder.getTotalAmount().amount())
                .isEqualByComparingTo("0.00");
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        mockMvc.perform(
                        get("/api/v1/orders/{id}", Long.MAX_VALUE)
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundWhenAddingNonExistingProduct() throws Exception {
        Order order = createOrder(uniqueCustomerId());

        String request = """
            {
                "productId": %d,
                "quantity": 2
            }
            """.formatted(Long.MAX_VALUE);

        mockMvc.perform(
                        post("/api/v1/orders/{id}/items", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestWhenAddingItemWithZeroQuantity() throws Exception {
        Order order = createOrder(uniqueCustomerId());
        Product product = createProduct();

        String request = """
            {
                "productId": %d,
                "quantity": 0
            }
            """.formatted(product.getId());

        mockMvc.perform(
                        post("/api/v1/orders/{id}/items", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenCreatingOrderWithInvalidCurrencyCode()
            throws Exception {
        String request = """
            {
                "customerId": %d,
                "notes": "Invalid currency test",
                "currencyCode": "US"
            }
            """.formatted(uniqueCustomerId());

        mockMvc.perform(
                        post("/api/v1/orders")
                                .with(user("order-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }

    private Order createOrder(Long customerId) throws Exception {
        String request = """
                {
                    "customerId": %d,
                    "notes": "Integration test",
                    "currencyCode": "USD"
                }
                """.formatted(customerId);

        mockMvc.perform(
                        post("/api/v1/orders")
                                .with(user("order-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated());

        return findOrderByCustomerId(customerId);
    }

    private Order createPendingOrderWithItem(
            Product product,
            int quantity
    ) throws Exception {
        Order order = createOrder(uniqueCustomerId());

        order.addItem(new OrderItem(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getPrice(),
                quantity
        ));

        order.submit();

        return orderRepository.save(order);
    }

    @Test
    void shouldReturnConflictWhenAddingInactiveProduct() throws Exception {
        Order order = createOrder(uniqueCustomerId());
        Product product = createProduct();

        product.deactivate();
        productRepository.save(product);

        String request = """
            {
                "productId": %d,
                "quantity": 2
            }
            """.formatted(product.getId());

        mockMvc.perform(
                        post("/api/v1/orders/{id}/items", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isConflict());
    }

    @Test
    void shouldConfirmOrderAndIssueInventorySuccessfully() throws Exception {
        // Arrange
        Product product = createProduct();
        Order order = createPendingOrderWithItem(product, 2);

        Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                .orElseThrow();

        inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 10)
        );

        // Act & Assert
        mockMvc.perform(
                        post("/api/v1/orders/{id}/confirm", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(order.getId()))
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));

        // Verify order
        Order confirmedOrder = orderRepository.findById(order.getId())
                .orElseThrow();

        assertThat(confirmedOrder.getStatus())
                .isEqualTo(OrderStatus.CONFIRMED);

        // Verify inventory
        Inventory updatedInventory = inventoryRepository
                .findByProductIdAndWarehouseId(
                        product.getId(),
                        warehouse.getId()
                )
                .orElseThrow();

        assertThat(updatedInventory.getQuantity()).isEqualTo(8);

        // Verify stock movement
        assertThat(stockMovementRepository.findByProductId(product.getId()))
                .anySatisfy(movement -> {
                    assertThat(movement.getType())
                            .isEqualTo(StockMovementType.OUT);
                    assertThat(movement.getQuantityChange()).isEqualTo(-2);
                    assertThat(movement.getQuantityAfter()).isEqualTo(8);
                });
    }

    @Test
    void shouldReturnConflictWhenInventoryIsInsufficient() throws Exception {
        // Arrange
        Product product = createProduct();
        Order order = createPendingOrderWithItem(product, 5);

        Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                .orElseThrow();

        inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 2)
        );

        // Act & Assert
        mockMvc.perform(
                        post("/api/v1/orders/{id}/confirm", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isConflict());

        // Order must remain PENDING
        Order unchangedOrder = orderRepository.findById(order.getId())
                .orElseThrow();

        assertThat(unchangedOrder.getStatus())
                .isEqualTo(OrderStatus.PENDING);

        // Inventory must remain unchanged
        Inventory unchangedInventory = inventoryRepository
                .findByProductIdAndWarehouseId(
                        product.getId(),
                        warehouse.getId()
                )
                .orElseThrow();

        assertThat(unchangedInventory.getQuantity()).isEqualTo(2);

        // No stock movement should be created
        assertThat(stockMovementRepository.findByProductId(product.getId()))
                .isEmpty();
    }

    @Test
    void shouldReturnNotFoundWhenConfirmingNonExistingOrder()
            throws Exception {

        mockMvc.perform(
                        post("/api/v1/orders/{id}/confirm", Long.MAX_VALUE)
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isNotFound());
    }
    @Test
    void shouldReturnConflictWhenInventoryDoesNotExist()
            throws Exception {

        Product product = createProduct();
        Order order = createPendingOrderWithItem(product, 2);

        mockMvc.perform(
                        post("/api/v1/orders/{id}/confirm", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isConflict());

        Order unchangedOrder = orderRepository.findById(order.getId())
                .orElseThrow();

        assertThat(unchangedOrder.getStatus())
                .isEqualTo(OrderStatus.PENDING);

        assertThat(stockMovementRepository.findByProductId(product.getId()))
                .isEmpty();
    }

    @Test
    void shouldRollbackInventoryAndOrderWhenStockMovementPersistenceFails()
            throws Exception {

        // Arrange
        Product product = createProduct();

        Order order = createPendingOrderWithItem(product, 2);

        Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                .orElseThrow();

        Inventory inventory = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 10)
        );

        doThrow(new RuntimeException(
                "Simulated stock movement persistence failure"
        )).when(stockMovementRepository).save(any(StockMovement.class));

        // Act
        mockMvc.perform(
                        post("/api/v1/orders/{id}/confirm", order.getId())
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andExpect(status().isInternalServerError());

        // Assert: Order must remain PENDING
        Order persistedOrder = orderRepository.findById(order.getId())
                .orElseThrow();

        assertThat(persistedOrder.getStatus())
                .isEqualTo(OrderStatus.PENDING);

        // Assert: Inventory must remain unchanged
        Inventory persistedInventory = inventoryRepository.findById(
                inventory.getId()
        ).orElseThrow();

        assertThat(persistedInventory.getQuantity()).isEqualTo(10);

        // Assert: No stock movement must be persisted
        assertThat(stockMovementRepository.findByProductId(product.getId()))
                .isEmpty();
    }

    @Test
    void shouldPreventConcurrentUpdatesToSameOrder() throws Exception {

        // Arrange
        Product product = createProduct();
        Order order = createPendingOrderWithItem(product, 2);

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger conflictCount = new AtomicInteger();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Act
            Future<?> first = executor.submit(() ->
                    updateOrderConcurrently(
                            order.getId(),
                            transactionTemplate,
                            ready,
                            start,
                            successCount,
                            conflictCount
                    )
            );

            Future<?> second = executor.submit(() ->
                    updateOrderConcurrently(
                            order.getId(),
                            transactionTemplate,
                            ready,
                            start,
                            successCount,
                            conflictCount
                    )
            );

            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();

            start.countDown();

            first.get(20, TimeUnit.SECONDS);
            second.get(20, TimeUnit.SECONDS);

            // Assert
            assertThat(successCount.get()).isEqualTo(1);
            assertThat(conflictCount.get()).isEqualTo(1);

            Order persistedOrder = orderRepository.findById(order.getId())
                    .orElseThrow();

            assertThat(persistedOrder.getStatus())
                    .isEqualTo(OrderStatus.CONFIRMED);

        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void shouldPreventConcurrentOrdersFromOversellingInventory()
            throws Exception {

        // Arrange
        Product product = createProduct();

        Order orderA = createPendingOrderWithItem(product, 7);
        Order orderB = createPendingOrderWithItem(product, 7);

        Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                .orElseThrow();

        Inventory inventory = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 10)
        );

        CountDownLatch bothReadInventory = new CountDownLatch(2);
        CountDownLatch allowUpdate = new CountDownLatch(1);

        doAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Optional<Inventory> result =
                    (Optional<Inventory>) invocation.callRealMethod();

            if (result.isPresent()) {
                bothReadInventory.countDown();

                if (!allowUpdate.await(15, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Timed out waiting for concurrent inventory reads"
                    );
                }
            }

            return result;

        }).when(inventoryRepository).findByProductIdAndWarehouseId(
                product.getId(),
                warehouse.getId()
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Act
            Future<Integer> first = executor.submit(
                    () -> confirmOrderConcurrently(orderA.getId())
            );

            Future<Integer> second = executor.submit(
                    () -> confirmOrderConcurrently(orderB.getId())
            );

            assertThat(bothReadInventory.await(15, TimeUnit.SECONDS))
                    .isTrue();

            allowUpdate.countDown();

            int firstStatus = first.get(30, TimeUnit.SECONDS);
            int secondStatus = second.get(30, TimeUnit.SECONDS);

            // Assert: Only one request succeeds
            assertThat(List.of(firstStatus, secondStatus))
                    .containsExactlyInAnyOrder(200, 409);

            // Assert: Inventory must not be oversold
            Inventory persistedInventory = inventoryRepository.findById(
                    inventory.getId()
            ).orElseThrow();

            assertThat(persistedInventory.getQuantity()).isEqualTo(3);

            // Assert: Only one order is confirmed
            Order persistedOrderA = orderRepository.findById(orderA.getId())
                    .orElseThrow();

            Order persistedOrderB = orderRepository.findById(orderB.getId())
                    .orElseThrow();

            assertThat(List.of(
                    persistedOrderA.getStatus(),
                    persistedOrderB.getStatus()
            )).containsExactlyInAnyOrder(
                    OrderStatus.CONFIRMED,
                    OrderStatus.PENDING
            );

            // Assert: Only one stock movement is recorded
            List<StockMovement> movements =
                    stockMovementRepository.findByProductId(product.getId());

            assertThat(movements).hasSize(1);
            assertThat(movements.getFirst().getType())
                    .isEqualTo(StockMovementType.OUT);
            assertThat(movements.getFirst().getQuantityChange())
                    .isEqualTo(-7);
            assertThat(movements.getFirst().getQuantityAfter())
                    .isEqualTo(3);

        } finally {
            allowUpdate.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void shouldPreventConcurrentMultiItemOrdersFromCausingInventoryInconsistency()
            throws Exception {

        // Arrange
        Product productA = createProduct();
        Product productB = createProduct();

        // Both orders deliberately add Product B before Product A.
        Order orderA = createPendingMultiItemOrder(
                productB, productA, 2
        );

        Order orderB = createPendingMultiItemOrder(
                productB, productA, 2
        );

        Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                .orElseThrow();

        Inventory inventoryA = inventoryRepository.save(
                new Inventory(productA.getId(), warehouse.getId(), 10)
        );

        Inventory inventoryB = inventoryRepository.save(
                new Inventory(productB.getId(), warehouse.getId(), 10)
        );

        CountDownLatch bothReadInventory = new CountDownLatch(2);
        CountDownLatch allowUpdate = new CountDownLatch(1);

        doAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Optional<Inventory> result =
                    (Optional<Inventory>) invocation.callRealMethod();

            if (result.isPresent()) {
                bothReadInventory.countDown();

                if (!allowUpdate.await(15, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Timed out waiting for concurrent inventory reads"
                    );
                }
            }

            return result;

        }).when(inventoryRepository).findByProductIdAndWarehouseId(
                anyLong(),
                eq(warehouse.getId())
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Act
            Future<Integer> first = executor.submit(
                    () -> confirmOrderConcurrently(orderA.getId())
            );

            Future<Integer> second = executor.submit(
                    () -> confirmOrderConcurrently(orderB.getId())
            );

            assertThat(bothReadInventory.await(15, TimeUnit.SECONDS))
                    .isTrue();

            allowUpdate.countDown();

            int firstStatus = first.get(30, TimeUnit.SECONDS);
            int secondStatus = second.get(30, TimeUnit.SECONDS);

            // Assert: exactly one confirmation succeeds.
            assertThat(List.of(firstStatus, secondStatus))
                    .containsExactlyInAnyOrder(200, 409);

            // Both inventories must be updated atomically.
            Inventory persistedA = inventoryRepository.findById(
                    inventoryA.getId()
            ).orElseThrow();

            Inventory persistedB = inventoryRepository.findById(
                    inventoryB.getId()
            ).orElseThrow();

            assertThat(persistedA.getQuantity()).isEqualTo(8);
            assertThat(persistedB.getQuantity()).isEqualTo(8);

            // Exactly one order must be confirmed.
            Order persistedOrderA = orderRepository.findById(orderA.getId())
                    .orElseThrow();

            Order persistedOrderB = orderRepository.findById(orderB.getId())
                    .orElseThrow();

            assertThat(List.of(
                    persistedOrderA.getStatus(),
                    persistedOrderB.getStatus()
            )).containsExactlyInAnyOrder(
                    OrderStatus.CONFIRMED,
                    OrderStatus.PENDING
            );

            // Exactly two OUT movements must exist.
            List<StockMovement> movementsA =
                    stockMovementRepository.findByProductId(productA.getId());

            List<StockMovement> movementsB =
                    stockMovementRepository.findByProductId(productB.getId());

            assertThat(movementsA).hasSize(1);
            assertThat(movementsB).hasSize(1);

            assertThat(movementsA.getFirst().getQuantityChange()).isEqualTo(-2);
            assertThat(movementsA.getFirst().getQuantityAfter()).isEqualTo(8);

            assertThat(movementsB.getFirst().getQuantityChange()).isEqualTo(-2);
            assertThat(movementsB.getFirst().getQuantityAfter()).isEqualTo(8);

        } finally {
            allowUpdate.countDown();
            executor.shutdownNow();
        }
    }

    private Order findOrderByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId)
                .stream()
                .findFirst()
                .orElseThrow();
    }

    private Product createProduct() {
        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Category category = categoryRepository.save(
                new Category(
                        "Order Category " + testId,
                        "Category for order integration test"
                )
        );

        return productRepository.save(
                new Product(
                        category.getId(),
                        "ORDER-" + testId,
                        "Order Product " + testId,
                        "Product for order integration test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );
    }

    @Test
    void shouldHandleConcurrentOrderConfirmationAndCancellation() throws Exception {

        // Arrange
        Product product = createProduct();
        Order order = createPendingOrderWithItem(product, 2);

        Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                .orElseThrow();

        Inventory inventory = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 10)
        );

        CountDownLatch bothRequestsStarted = new CountDownLatch(2);
        CountDownLatch allowRequests = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Act
            Future<Integer> confirmResult = executor.submit(() -> {
                bothRequestsStarted.countDown();
                if (!allowRequests.await(15, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to start confirmation");
                }
                return confirmOrderConcurrently(order.getId());
            });

            Future<Integer> cancelResult = executor.submit(() -> {
                bothRequestsStarted.countDown();
                if (!allowRequests.await(15, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to start cancellation");
                }
                return cancelOrderConcurrently(order.getId());
            });

            assertThat(bothRequestsStarted.await(15, TimeUnit.SECONDS)).isTrue();
            allowRequests.countDown();

            int confirmStatus = confirmResult.get(30, TimeUnit.SECONDS);
            int cancelStatus = cancelResult.get(30, TimeUnit.SECONDS);

            // Assert
            assertThat(List.of(confirmStatus, cancelStatus))
                    .containsExactlyInAnyOrder(200, 409);

            Order persistedOrder = orderRepository.findById(order.getId())
                    .orElseThrow();

            Inventory persistedInventory = inventoryRepository.findById(inventory.getId())
                    .orElseThrow();

            List<StockMovement> movements =
                    stockMovementRepository.findByProductId(product.getId());

            if (confirmStatus == 200) {
                assertThat(persistedOrder.getStatus())
                        .isEqualTo(OrderStatus.CONFIRMED);

                assertThat(persistedInventory.getQuantity()).isEqualTo(8);

                assertThat(movements).hasSize(1);
                assertThat(movements.getFirst().getType())
                        .isEqualTo(StockMovementType.OUT);
                assertThat(movements.getFirst().getQuantityChange()).isEqualTo(-2);
            } else {
                assertThat(persistedOrder.getStatus())
                        .isEqualTo(OrderStatus.CANCELLED);

                assertThat(persistedInventory.getQuantity()).isEqualTo(10);
                assertThat(movements).isEmpty();
            }
        } finally {
            allowRequests.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void shouldRestoreInventoryOnlyOnceWhenOrderIsCancelledConcurrently()
            throws Exception {

        // Arrange
        Product product = createProduct();
        Order order = createPendingOrderWithItem(product, 2);

        Warehouse warehouse = warehouseRepository.findByCode("MAIN")
                .orElseThrow();

        Inventory inventory = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 10)
        );

        // Confirm first: inventory 10 -> 8, movement OUT -2.
        mockMvc.perform(
                post("/api/v1/orders/{id}/confirm", order.getId())
                        .with(user("order-test-user").roles("MANAGER"))
        ).andExpect(status().isOk());

        CountDownLatch bothRequestsStarted = new CountDownLatch(2);
        CountDownLatch allowRequests = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Act
            Future<Integer> first = executor.submit(() -> {
                bothRequestsStarted.countDown();

                if (!allowRequests.await(15, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to start cancellation");
                }

                return cancelOrderConcurrently(order.getId());
            });

            Future<Integer> second = executor.submit(() -> {
                bothRequestsStarted.countDown();

                if (!allowRequests.await(15, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to start cancellation");
                }

                return cancelOrderConcurrently(order.getId());
            });

            assertThat(bothRequestsStarted.await(15, TimeUnit.SECONDS))
                    .isTrue();

            allowRequests.countDown();

            int firstStatus = first.get(30, TimeUnit.SECONDS);
            int secondStatus = second.get(30, TimeUnit.SECONDS);

            // Assert: only one cancellation succeeds.
            assertThat(List.of(firstStatus, secondStatus))
                    .containsExactlyInAnyOrder(200, 409);

            Order persistedOrder = orderRepository.findById(order.getId())
                    .orElseThrow();

            assertThat(persistedOrder.getStatus())
                    .isEqualTo(OrderStatus.CANCELLED);

            Inventory persistedInventory = inventoryRepository.findById(
                    inventory.getId()
            ).orElseThrow();

            // Initial 10 -> confirm 8 -> cancel 10.
            assertThat(persistedInventory.getQuantity()).isEqualTo(10);

            List<StockMovement> movements =
                    stockMovementRepository.findByProductId(product.getId());

            assertThat(movements).hasSize(2);

            assertThat(movements)
                    .extracting(StockMovement::getType)
                    .containsExactlyInAnyOrder(
                            StockMovementType.OUT,
                            StockMovementType.IN
                    );

            assertThat(movements)
                    .extracting(StockMovement::getQuantityChange)
                    .containsExactlyInAnyOrder(-2, 2);

            assertThat(movements)
                    .filteredOn(movement ->
                            movement.getType() == StockMovementType.IN)
                    .singleElement()
                    .satisfies(movement ->
                            assertThat(movement.getQuantityAfter()).isEqualTo(10)
                    );

        } finally {
            allowRequests.countDown();
            executor.shutdownNow();
        }
    }

    private Long uniqueCustomerId() {
        return ThreadLocalRandom.current()
                .nextLong(1_000_000L, Long.MAX_VALUE);
    }

    private void updateOrderConcurrently(
            Long orderId,
            TransactionTemplate transactionTemplate,
            CountDownLatch ready,
            CountDownLatch start,
            AtomicInteger successCount,
            AtomicInteger conflictCount
    ) {
        try {
            transactionTemplate.execute(status -> {

                Order order = orderRepository.findById(orderId)
                        .orElseThrow();

                order.confirm();

                ready.countDown();

                try {
                    if (!start.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException(
                                "Timed out waiting for concurrent transactions"
                        );
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(exception);
                }

                orderRepository.save(order);

                return null;
            });

            successCount.incrementAndGet();

        } catch (org.springframework.dao.OptimisticLockingFailureException exception) {
            conflictCount.incrementAndGet();
        }
    }

    private int cancelOrderConcurrently(Long orderId) throws Exception {
        MvcResult result = mockMvc.perform(
                        post("/api/v1/orders/{id}/cancel", orderId)
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andReturn();

        return result.getResponse().getStatus();
    }
    private int confirmOrderConcurrently(Long orderId) throws Exception {
        MvcResult result = mockMvc.perform(
                        post("/api/v1/orders/{id}/confirm", orderId)
                                .with(user("order-test-user").roles("MANAGER"))
                )
                .andReturn();

        return result.getResponse().getStatus();
    }
    private Order createPendingMultiItemOrder(
            Product firstProduct,
            Product secondProduct,
            int quantity
    ) throws Exception {

        Order order = createOrder(uniqueCustomerId());

        order.addItem(new OrderItem(
                firstProduct.getId(),
                firstProduct.getSku(),
                firstProduct.getName(),
                firstProduct.getPrice(),
                quantity
        ));

        order.addItem(new OrderItem(
                secondProduct.getId(),
                secondProduct.getSku(),
                secondProduct.getName(),
                secondProduct.getPrice(),
                quantity
        ));

        order.submit();

        return orderRepository.save(order);
    }
}