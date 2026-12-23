package com.retailhub.infrastructure.persistence.adapter.order;

import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.valueobject.Money;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import com.retailhub.application.port.output.repository.OrderRepository;
import com.retailhub.infrastructure.InfrastructureTestApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = InfrastructureTestApplication.class
)
@ActiveProfiles("test")
@ContextConfiguration(classes = InfrastructureTestApplication.class)
class OrderRepositoryAdapterIntegrationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category category;

    @BeforeEach
    void setUp() {

        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        category = categoryRepository.save(
                new Category(
                        "Product Integration Category" + testId,
                        "Category for product integration tests"
                )
        );
    }

    @Test
    void shouldSaveAndFindOrderWithItems() {
        // Arrange
        Order order = createOrder();

        // Act
        Order savedOrder = orderRepository.save(order);

        // Force database read instead of relying on the same persistence context.
        Order foundOrder = orderRepository.findById(savedOrder.getId())
                .orElseThrow();

        // Assert
        assertThat(savedOrder.getId()).isNotNull();

        assertThat(foundOrder.getOrderNumber())
                .isEqualTo(order.getOrderNumber());

        assertThat(foundOrder.getCustomerId())
                .isEqualTo(100L);

        assertThat(foundOrder.getItems())
                .hasSize(2);

        assertThat(foundOrder.getTotalAmount().amount())
                .isEqualByComparingTo("250.00");

        assertThat(foundOrder.getItems())
                .extracting(OrderItem::getProductId)
                .containsExactlyInAnyOrder(
                        order.getItems().get(0).getProductId(),
                        order.getItems().get(1).getProductId()
                );
    }

    @Test
    void shouldFindOrderByOrderNumber() {
        // Arrange
        Order savedOrder = orderRepository.save(createOrder());

        // Act
        Order foundOrder = orderRepository
                .findByOrderNumber(savedOrder.getOrderNumber())
                .orElseThrow();

        // Assert
        assertThat(foundOrder.getId()).isEqualTo(savedOrder.getId());
        assertThat(foundOrder.getOrderNumber())
                .isEqualTo(savedOrder.getOrderNumber());
        assertThat(foundOrder.getItems()).hasSize(2);
    }

    @Test
    void shouldFindOrdersByCustomerId() throws InterruptedException {
        // Arrange
        Long customerId = Math.abs(
                UUID.randomUUID().getMostSignificantBits()
        );

        Order firstOrder = Order.create(
                customerId,
                "First order",
                "USD"
        );

        firstOrder.addItem(
                createItem(
                        createProduct("Product A"),
                        "SKU-A-" + UUID.randomUUID().toString().substring(0, 8),
                        "Product A",
                        "100.00",
                        1
                )
        );

        Order savedFirstOrder = orderRepository.save(firstOrder);

        Thread.sleep(20);

        Order secondOrder = Order.create(
                customerId,
                "Second order",
                "USD"
        );

        secondOrder.addItem(
                createItem(
                        createProduct("Product B"),
                        "SKU-B-" + UUID.randomUUID().toString().substring(0, 8),
                        "Product B",
                        "50.00",
                        1
                )
        );

        Order savedSecondOrder = orderRepository.save(secondOrder);

        // Act
        List<Order> orders = orderRepository.findByCustomerId(customerId);

        // Assert
        assertThat(orders).hasSize(2);

        assertThat(orders.get(0).getId())
                .isEqualTo(savedSecondOrder.getId());

        assertThat(orders.get(1).getId())
                .isEqualTo(savedFirstOrder.getId());
    }

    @Test
    void shouldReturnEmptyWhenOrderDoesNotExist() {
        // Act
        var result = orderRepository.findById(Long.MAX_VALUE);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void shouldUpdateOrderAndReplaceItems() {
        // Arrange
        Order savedOrder = orderRepository.save(createOrder());

        Order orderToUpdate = orderRepository.findById(savedOrder.getId())
                .orElseThrow();

        List<Long> oldProductIds = orderToUpdate.getItems()
                .stream()
                .map(OrderItem::getProductId)
                .toList();

        oldProductIds.forEach(orderToUpdate::removeItem);

        Long newProductId = createProduct("Product C");

        orderToUpdate.addItem(
                createItem(
                        newProductId,
                        "SKU-003",
                        "Product C",
                        "100.00",
                        1
                )
        );

        // Act
        Order updatedOrder = orderRepository.save(orderToUpdate);

        // Assert
        Order foundOrder = orderRepository.findById(savedOrder.getId())
                .orElseThrow();

        assertThat(updatedOrder.getId()).isEqualTo(savedOrder.getId());
        assertThat(foundOrder.getItems()).hasSize(1);
        assertThat(foundOrder.getItems().getFirst().getProductId())
                .isEqualTo(newProductId);

        assertThat(foundOrder.getTotalAmount().amount())
                .isEqualByComparingTo("100.00");
    }

    @Test
    void shouldRemoveOldItemsWhenReplacingOrderItems() {

        // Arrange
        Order savedOrder = orderRepository.save(createOrder());

        Order orderToUpdate = orderRepository.findById(savedOrder.getId())
                .orElseThrow();

        List<Long> oldProductIds = orderToUpdate.getItems()
                .stream()
                .map(OrderItem::getProductId)
                .toList();

        oldProductIds.forEach(orderToUpdate::removeItem);

        Long newProductId = createProduct("Product C");

        orderToUpdate.addItem(
                createItem(
                        newProductId,
                        "SKU-003",
                        "Product C",
                        "100.00",
                        1
                )
        );

        // Act
        orderRepository.save(orderToUpdate);

        // Assert
        Order foundOrder = orderRepository.findById(savedOrder.getId())
                .orElseThrow();

        assertThat(foundOrder.getItems())
                .extracting(OrderItem::getProductId)
                .containsExactly(newProductId);
    }

    private Order createOrder() {

        Long productId1 = createProduct("Product A");
        Long productId2 = createProduct("Product B");

        Order order = Order.create(100L, "Integration test order", "USD");

        order.addItem(
                createItem(productId1, "SKU-001", "Product A", "100.00", 2)
        );

        order.addItem(
                createItem(productId2, "SKU-002", "Product B", "50.00", 1)
        );

        return order;
    }

    private OrderItem createItem(
            Long productId,
            String sku,
            String productName,
            String price,
            int quantity
    ) {
        return new OrderItem(
                productId,
                sku,
                productName,
                Money.of(new BigDecimal(price), "USD"),
                quantity
        );
    }

    private Long createProduct(String name) {
        String sku = uniqueSku("ORDER-TEST-");
        Product product = new Product(
                category.getId(), // categoryId
                sku,
                name,
                "Integration test product",
                Money.of(new BigDecimal("100.00"), "USD")
        );

        return productRepository.save(product).getId();
    }

    private String uniqueSku(String prefix) {
        return prefix + "-" + UUID.randomUUID()
                .toString()
                .substring(0, 8);
    }
}