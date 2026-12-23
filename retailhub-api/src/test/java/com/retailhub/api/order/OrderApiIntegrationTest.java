package com.retailhub.api.order;

import com.retailhub.api.RetailHubApplication;
import com.retailhub.application.port.output.repository.*;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.Warehouse;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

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

    private Long uniqueCustomerId() {
        return ThreadLocalRandom.current()
                .nextLong(1_000_000L, Long.MAX_VALUE);
    }
}