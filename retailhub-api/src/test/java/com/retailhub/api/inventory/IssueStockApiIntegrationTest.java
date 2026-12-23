
package com.retailhub.api.inventory;

import com.retailhub.api.RetailHubApplication;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.application.port.output.repository.InventoryRepository;
import com.retailhub.application.port.output.repository.StockMovementRepository;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.StockMovement;
import com.retailhub.domain.valueobject.Money;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest(classes = RetailHubApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IssueStockApiIntegrationTest {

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
    void shouldIssueStockSuccessfully() throws Exception {
        // Arrange
        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Category category = categoryRepository.save(
                new Category(
                        "Issue Category " + testId,
                        "Category for issue stock integration test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "ISSUE-" + testId,
                        "Issue Product " + testId,
                        "Product for issue stock integration test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "ISSUE-WH-" + testId,
                        "Issue Warehouse " + testId,
                        "Ho Chi Minh City"
                )
        );

        // Initial inventory: 100
        inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 100)
        );

        String request = """
                {
                    "productId": %d,
                    "warehouseId": %d,
                    "quantity": 30,
                    "reason": "Customer order"
                }
                """.formatted(product.getId(), warehouse.getId());

        // Act
        MvcResult result = mockMvc.perform(
                        post("/api/v1/stock-movements/issue")
                                .with(user("inventory-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andDo(print())
                .andExpect(status().isCreated())
                .andReturn();

        // Assert: Location header
        String location = result.getResponse()
                .getHeader("Location");

        assertThat(location)
                .isNotNull()
                .startsWith("/api/v1/stock-movements/");

        // Assert: Inventory quantity
        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(
                        product.getId(),
                        warehouse.getId()
                )
                .orElseThrow();

        assertThat(inventory.getQuantity()).isEqualTo(70);

        // Assert: Stock movement
        StockMovement movement = stockMovementRepository
                .findByProductId(product.getId())
                .stream()
                .findFirst()
                .orElseThrow();

        assertThat(movement.getType().name()).isEqualTo("OUT");
        assertThat(movement.getQuantityChange()).isEqualTo(-30);
        assertThat(movement.getQuantityAfter()).isEqualTo(70);
        assertThat(movement.getReason()).isEqualTo("Customer order");

        // Assert: Response
        assertThat(result.getResponse().getContentAsString())
                .contains("Stock issued successfully");
    }

    @Test
    void shouldRejectIssueWhenInsufficientStock() throws Exception {
        // Arrange
        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Category category = categoryRepository.save(
                new Category(
                        "Insufficient Category " + testId,
                        "Category for insufficient stock test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "INSUFFICIENT-" + testId,
                        "Insufficient Product " + testId,
                        "Product for insufficient stock test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "INSUFFICIENT-WH-" + testId,
                        "Insufficient Warehouse " + testId,
                        "Ho Chi Minh City"
                )
        );

        // Initial inventory: 20
        inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 20)
        );

        String request = """
                {
                    "productId": %d,
                    "warehouseId": %d,
                    "quantity": 50,
                    "reason": "Customer order"
                }
                """.formatted(product.getId(), warehouse.getId());

        // Act
        mockMvc.perform(
                        post("/api/v1/stock-movements/issue")
                                .with(user("inventory-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andDo(print())
                .andExpect(status().isBadRequest());

        // Assert: Inventory remains unchanged
        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(
                        product.getId(),
                        warehouse.getId()
                )
                .orElseThrow();

        assertThat(inventory.getQuantity()).isEqualTo(20);

        // Assert: No stock movement was created
        assertThat(stockMovementRepository.findByProductId(product.getId()))
                .isEmpty();
    }
}
