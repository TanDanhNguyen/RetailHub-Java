package com.retailhub.api.controller;

import com.retailhub.application.dto.response.order.OrderItemResponse;
import com.retailhub.application.dto.response.order.OrderResponse;
import com.retailhub.application.port.input.order.AddOrderItemUseCase;
import com.retailhub.application.port.input.order.CreateOrderUseCase;
import com.retailhub.application.port.input.order.GetCustomerOrdersUseCase;
import com.retailhub.application.port.input.order.GetOrderUseCase;
import com.retailhub.application.port.input.order.RemoveOrderItemUseCase;
import com.retailhub.domain.order.OrderStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateOrderUseCase createOrderUseCase;

    @MockitoBean
    private AddOrderItemUseCase addOrderItemUseCase;

    @MockitoBean
    private RemoveOrderItemUseCase removeOrderItemUseCase;

    @MockitoBean
    private GetOrderUseCase getOrderUseCase;

    @MockitoBean
    private GetCustomerOrdersUseCase getCustomerOrdersUseCase;

    private OrderResponse createOrderResponse() {
        OrderItemResponse item = new OrderItemResponse(
                1L,
                10L,
                "SKU-001",
                "Test Product",
                new BigDecimal("10.00"),
                2,
                new BigDecimal("20.00")
        );

        return new OrderResponse(
                1L,
                "ORD-TEST-001",
                100L,
                OrderStatus.DRAFT,
                new BigDecimal("20.00"),
                "USD",
                "Test order",
                List.of(item)
        );
    }

    @Test
    void shouldCreateOrderSuccessfully() throws Exception {
        when(createOrderUseCase.createOrder(any()))
                .thenReturn(createOrderResponse());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType("application/json")
                        .content("""
                                {
                                    "customerId": 100,
                                    "notes": "Test order",
                                    "currencyCode": "USD"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.customerId").value(100))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.totalAmount").value(20.00));

        verify(createOrderUseCase).createOrder(any());
    }

    @Test
    void shouldReturnBadRequestWhenCreatingOrderWithInvalidRequest()
            throws Exception {

        mockMvc.perform(post("/api/v1/orders")
                        .contentType("application/json")
                        .content("""
                                {
                                    "customerId": -1,
                                    "notes": "Test order",
                                    "currencyCode": "usd"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createOrderUseCase);
    }

    @Test
    void shouldGetOrderByIdSuccessfully() throws Exception {
        when(getOrderUseCase.getOrder(1L))
                .thenReturn(createOrderResponse());

        mockMvc.perform(get("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.orderNumber")
                        .value("ORD-TEST-001"))
                .andExpect(jsonPath("$.data.items[0].productId").value(10));

        verify(getOrderUseCase).getOrder(1L);
    }

    @Test
    void shouldGetOrdersByCustomerIdSuccessfully() throws Exception {
        when(getCustomerOrdersUseCase.getCustomerOrders(100L))
                .thenReturn(List.of(createOrderResponse()));

        mockMvc.perform(get("/api/v1/orders/customer/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].customerId").value(100));

        verify(getCustomerOrdersUseCase).getCustomerOrders(100L);
    }

    @Test
    void shouldAddItemToOrderSuccessfully() throws Exception {
        when(addOrderItemUseCase.addItem(any()))
                .thenReturn(createOrderResponse());

        mockMvc.perform(post("/api/v1/orders/1/items")
                        .contentType("application/json")
                        .content("""
                                {
                                    "productId": 10,
                                    "quantity": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.items[0].quantity").value(2));

        verify(addOrderItemUseCase).addItem(any());
    }

    @Test
    void shouldReturnBadRequestWhenAddingItemWithInvalidQuantity()
            throws Exception {

        mockMvc.perform(post("/api/v1/orders/1/items")
                        .contentType("application/json")
                        .content("""
                                {
                                    "productId": 10,
                                    "quantity": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(addOrderItemUseCase);
    }

    @Test
    void shouldRemoveItemFromOrderSuccessfully() throws Exception {
        when(removeOrderItemUseCase.removeItem(any()))
                .thenReturn(createOrderResponse());

        mockMvc.perform(delete("/api/v1/orders/1/items/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));

        verify(removeOrderItemUseCase).removeItem(any());
    }
}