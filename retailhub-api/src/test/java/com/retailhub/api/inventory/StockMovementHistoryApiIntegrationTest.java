
package com.retailhub.api.inventory;

import com.retailhub.api.RetailHubApplication;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.application.port.output.repository.StockMovementRepository;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.Warehouse;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = RetailHubApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StockMovementHistoryApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Test
    void shouldGetStockMovementById() throws Exception {
        // Arrange
        TestData data = createTestData("GET-ID");

        Long movementId = receiveStock(data, 50);

        // Act
        MvcResult result = mockMvc.perform(
                        get("/api/v1/stock-movements/{id}", movementId)
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        String response = result.getResponse().getContentAsString();

        assertThat(response)
                .contains(movementId.toString())
                .contains(data.productId().toString())
                .contains(data.warehouseId().toString())
                .contains("IN")
                .contains("50");
    }

    @Test
    void shouldGetStockMovementsByProductId() throws Exception {
        // Arrange
        TestData data = createTestData("GET-PRODUCT");

        Long firstMovementId = receiveStock(data, 30);
        Long secondMovementId = receiveStock(data, 20);

        // Act
        MvcResult result = mockMvc.perform(
                        get("/api/v1/stock-movements")
                                .param("productId", data.productId().toString())
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        String response = result.getResponse().getContentAsString();

        assertThat(response)
                .contains(firstMovementId.toString())
                .contains(secondMovementId.toString())
                .contains(data.productId().toString());
    }

    @Test
    void shouldGetStockMovementsByWarehouseId() throws Exception {
        // Arrange
        TestData data = createTestData("GET-WAREHOUSE");

        Long movementId = receiveStock(data, 40);

        // Act
        MvcResult result = mockMvc.perform(
                        get("/api/v1/stock-movements")
                                .param("warehouseId", data.warehouseId().toString())
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        String response = result.getResponse().getContentAsString();

        assertThat(response)
                .contains(movementId.toString())
                .contains(data.productId().toString())
                .contains(data.warehouseId().toString());
    }

    @Test
    void shouldReturnBadRequestWhenBothFiltersAreProvided() throws Exception {
        // Arrange
        TestData data = createTestData("BOTH-FILTERS");

        // Act & Assert
        mockMvc.perform(
                        get("/api/v1/stock-movements")
                                .param("productId", data.productId().toString())
                                .param("warehouseId", data.warehouseId().toString())
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenNoFilterIsProvided() throws Exception {
        mockMvc.perform(
                        get("/api/v1/stock-movements")
                                .with(user("inventory-test-user").roles("MANAGER"))
                )
                .andExpect(status().isBadRequest());
    }

    private TestData createTestData(String prefix) {
        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Category category = categoryRepository.save(
                new Category(
                        prefix + " Category " + testId,
                        "Category for stock movement history test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        prefix + "-" + testId,
                        prefix + " Product " + testId,
                        "Product for stock movement history test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        prefix + "-WH-" + testId,
                        prefix + " Warehouse " + testId,
                        "Ho Chi Minh City"
                )
        );

        return new TestData(product.getId(), warehouse.getId());
    }

    private Long receiveStock(TestData data, int quantity) throws Exception {
        String request = """
                {
                    "productId": %d,
                    "warehouseId": %d,
                    "quantity": %d,
                    "reason": "History integration test"
                }
                """.formatted(
                data.productId(),
                data.warehouseId(),
                quantity
        );

        MvcResult result = mockMvc.perform(
                        post("/api/v1/stock-movements/receive")
                                .with(user("inventory-test-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated())
                .andReturn();

        String location = result.getResponse().getHeader("Location");

        assertThat(location).isNotNull();

        return Long.valueOf(
                location.substring(location.lastIndexOf('/') + 1)
        );
    }

    private record TestData(
            Long productId,
            Long warehouseId
    ) {}
}
