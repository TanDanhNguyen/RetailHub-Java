
package com.retailhub.api.inventory;

import com.retailhub.api.RetailHubApplication;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.application.port.output.repository.InventoryRepository;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.valueobject.Money;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = RetailHubApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventoryQueryApiIntegrationTest {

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

    @Test
    void shouldGetInventoryById() throws Exception {
        // Arrange
        TestData data = createInventory(100);

        // Act
        MvcResult result = mockMvc.perform(
                        get("/api/v1/inventory/{id}", data.inventoryId())
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        String response = result.getResponse().getContentAsString();

        assertThat(response)
                .contains(data.inventoryId().toString())
                .contains(data.productId().toString())
                .contains(data.warehouseId().toString())
                .contains("\"quantity\":100");
    }

    @Test
    void shouldGetInventoryByProductId() throws Exception {
        // Arrange
        TestData data = createInventory(75);

        // Act
        MvcResult result = mockMvc.perform(
                        get("/api/v1/inventory")
                                .param("productId", data.productId().toString())
                                .param("warehouseId", data.warehouseId().toString())
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        String response = result.getResponse().getContentAsString();

        assertThat(response)
                .contains(data.productId().toString())
                .contains(data.warehouseId().toString())
                .contains("\"quantity\":75");
    }

    @Test
    void shouldGetInventoryByWarehouseId() throws Exception {
        // Arrange
        TestData data = createInventory(60);

        // Act
        MvcResult result = mockMvc.perform(
                        get("/api/v1/inventory")
                                .param("productId", data.productId.toString())
                                .param("warehouseId", data.warehouseId().toString())
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        String response = result.getResponse().getContentAsString();

        assertThat(response)
                .contains(data.productId().toString())
                .contains(data.warehouseId().toString())
                .contains("\"quantity\":60");
    }

    @Test
    void shouldReturnNotFoundWhenInventoryDoesNotExist() throws Exception {
        // Arrange
        Long nonExistingId = Long.MAX_VALUE;

        // Act & Assert
        mockMvc.perform(
                        get("/api/v1/inventory/{id}", nonExistingId)
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isNotFound());
    }

    private TestData createInventory(int quantity) {
        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Category category = categoryRepository.save(
                new Category(
                        "Inventory Query Category " + testId,
                        "Category for inventory query integration test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "INV-QUERY-" + testId,
                        "Inventory Query Product " + testId,
                        "Product for inventory query integration test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "INV-QUERY-WH-" + testId,
                        "Inventory Query Warehouse " + testId,
                        "Ho Chi Minh City"
                )
        );

        Inventory inventory = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), quantity)
        );

        return new TestData(
                inventory.getId(),
                product.getId(),
                warehouse.getId()
        );
    }

    private record TestData(
            Long inventoryId,
            Long productId,
            Long warehouseId
    ) {}
}
