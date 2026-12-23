package com.retailhub.api.order;

import com.retailhub.api.RetailHubApplication;
import com.retailhub.application.port.output.repository.OrderRepository;
import com.retailhub.domain.order.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = RetailHubApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "order-security-test", roles = "MANAGER")
class OrderApiSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldAllowStaffToReadOrder() throws Exception {
        Order order = createOrder();

        mockMvc.perform(
                        get("/api/v1/orders/{id}", order.getId())
                                .with(user("staff-user").roles("STAFF"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(order.getId()));
    }

    @Test
    void shouldForbidStaffFromCreatingOrder() throws Exception {
        mockMvc.perform(
                        post("/api/v1/orders")
                                .with(user("staff-user").roles("STAFF"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createOrderRequest())
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowManagerToCreateOrder() throws Exception {
        mockMvc.perform(
                        post("/api/v1/orders")
                                .with(user("manager-user").roles("MANAGER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createOrderRequest())
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNumber());
    }

    @Test
    void shouldAllowAdminToCreateOrder() throws Exception {
        mockMvc.perform(
                        post("/api/v1/orders")
                                .with(user("admin-user").roles("ADMIN"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createOrderRequest())
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNumber());
    }

    private Order createOrder() {
        Order order = Order.create(
                uniqueCustomerId(),
                "Security integration test",
                "USD"
        );

        return orderRepository.save(order);
    }

    private String createOrderRequest() {
        return """
                {
                    "customerId": %d,
                    "notes": "Security integration test",
                    "currencyCode": "USD"
                }
                """.formatted(uniqueCustomerId());
    }

    private Long uniqueCustomerId() {
        return ThreadLocalRandom.current()
                .nextLong(1_000_000L, Long.MAX_VALUE);
    }
}