
package com.retailhub.api.inventory;

import com.retailhub.api.RetailHubApplication;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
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

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = RetailHubApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventorySecurityIntegrationTest {

    private static final String RECEIVE_URL =
            "/api/v1/stock-movements/receive";

    private static final String ISSUE_URL =
            "/api/v1/stock-movements/issue";

    private static final String ADJUST_URL =
            "/api/v1/stock-movements/adjust";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Test
    void shouldRejectReceiveWhenQuantityIsZero() throws Exception {
        String request = """
                {
                    "productId": 1,
                    "warehouseId": 1,
                    "quantity": 0,
                    "reason": "Invalid receive"
                }
                """;

        mockMvc.perform(
                        post(RECEIVE_URL)
                                .with(user("manager-test").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectReceiveWhenProductIdIsInvalid() throws Exception {
        String request = """
                {
                    "productId": 0,
                    "warehouseId": 1,
                    "quantity": 10,
                    "reason": "Invalid product"
                }
                """;

        mockMvc.perform(
                        post(RECEIVE_URL)
                                .with(user("manager-test").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectIssueWhenQuantityIsNegative() throws Exception {
        String request = """
                {
                    "productId": 1,
                    "warehouseId": 1,
                    "quantity": -10,
                    "reason": "Invalid issue"
                }
                """;

        mockMvc.perform(
                        post(ISSUE_URL)
                                .with(user("manager-test").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectAdjustmentWhenQuantityChangeIsZero() throws Exception {
        String request = """
                {
                    "productId": 1,
                    "warehouseId": 1,
                    "quantityChange": 0,
                    "reason": "Invalid adjustment"
                }
                """;

        mockMvc.perform(
                        post(ADJUST_URL)
                                .with(user("manager-test").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldForbidStaffFromReceivingStock() throws Exception {
        String request = validReceiveRequest();

        mockMvc.perform(
                        post(RECEIVE_URL)
                                .with(user("staff-test").roles("STAFF"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldForbidStaffFromIssuingStock() throws Exception {
        String request = validIssueRequest();

        mockMvc.perform(
                        post(ISSUE_URL)
                                .with(user("staff-test").roles("STAFF"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldForbidStaffFromAdjustingStock() throws Exception {
        String request = validAdjustRequest();

        mockMvc.perform(
                        post(ADJUST_URL)
                                .with(user("staff-test").roles("STAFF"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowManagerToReceiveStock() throws Exception {
        // Arrange
        TestData data = createTestData();

        String request = """
                {
                    "productId": %d,
                    "warehouseId": %d,
                    "quantity": 50,
                    "reason": "Manager receive test"
                }
                """.formatted(data.productId(), data.warehouseId());

        // Act & Assert
        mockMvc.perform(
                        post(RECEIVE_URL)
                                .with(user("manager-test").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated());
    }

    private TestData createTestData() {
        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Category category = categoryRepository.save(
                new Category(
                        "Security Category " + testId,
                        "Category for security integration test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "SECURITY-" + testId,
                        "Security Product " + testId,
                        "Product for security integration test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "SECURITY-WH-" + testId,
                        "Security Warehouse " + testId,
                        "Ho Chi Minh City"
                )
        );

        return new TestData(product.getId(), warehouse.getId());
    }

    private String validReceiveRequest() {
        return """
                {
                    "productId": 1,
                    "warehouseId": 1,
                    "quantity": 10,
                    "reason": "Staff receive test"
                }
                """;
    }

    private String validIssueRequest() {
        return """
                {
                    "productId": 1,
                    "warehouseId": 1,
                    "quantity": 10,
                    "reason": "Staff issue test"
                }
                """;
    }

    private String validAdjustRequest() {
        return """
                {
                    "productId": 1,
                    "warehouseId": 1,
                    "quantityChange": 10,
                    "reason": "Staff adjustment test"
                }
                """;
    }

    private record TestData(
            Long productId,
            Long warehouseId
    ) {}
}
