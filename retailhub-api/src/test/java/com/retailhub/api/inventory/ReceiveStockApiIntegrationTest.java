package com.retailhub.api.inventory;

import com.retailhub.api.RetailHubApplication;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.InventoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.StockMovementRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.StockMovement;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.domain.valueobject.Money;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = RetailHubApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(
        username = "inventory-test-user",
        roles = "MANAGER"
)
class ReceiveStockApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Test
    void shouldReceiveStockSuccessfully() throws Exception {
        // Arrange
        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Category category = categoryRepository.save(
                new Category(
                        "Receive Category " + testId,
                        "Category for receive stock integration test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "RECEIVE-" + testId,
                        "Receive Product " + testId,
                        "Product for receive stock integration test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "RECEIVE-WH-" + testId,
                        "Receive Warehouse " + testId,
                        "Ho Chi Minh City"
                )
        );

        String request = """
                {
                    "productId": %d,
                    "warehouseId": %d,
                    "quantity": 50,
                    "reason": "Initial stock receiving"
                }
                """.formatted(product.getId(), warehouse.getId());

        // Act
        MvcResult result = mockMvc.perform(
                        post("/api/v1/stock-movements/receive")
                                .with(user("inventory-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated())
                .andReturn();

        // Assert: Location header
        String location = result.getResponse()
                .getHeader("Location");

        assertThat(location)
                .isNotNull()
                .startsWith("/api/v1/stock-movements/");

        // Assert: Inventory was created
        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(
                        product.getId(),
                        warehouse.getId()
                )
                .orElseThrow();

        assertThat(inventory.getQuantity()).isEqualTo(50);
        assertThat(inventory.getProductId()).isEqualTo(product.getId());
        assertThat(inventory.getWarehouseId()).isEqualTo(warehouse.getId());

        // Assert: Stock movement was recorded
        StockMovement movement = stockMovementRepository
                .findByProductId(product.getId())
                .stream()
                .findFirst()
                .orElseThrow();

        assertThat(movement.getProductId()).isEqualTo(product.getId());
        assertThat(movement.getWarehouseId()).isEqualTo(warehouse.getId());
        assertThat(movement.getType().name()).isEqualTo("IN");
        assertThat(movement.getQuantityChange()).isEqualTo(50);
        assertThat(movement.getQuantityAfter()).isEqualTo(50);
        assertThat(movement.getReason())
                .isEqualTo("Initial stock receiving");

        // Assert: Response body
        assertThat(result.getResponse().getContentAsString())
                .contains("Stock received successfully");
    }
}
