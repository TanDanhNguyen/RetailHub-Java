package com.retailhub.api.controller;

import com.retailhub.application.dto.inventory.InventoryResponse;
import com.retailhub.application.service.inventory.InventoryApplicationService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryApplicationService inventoryService;

    @Test
    void shouldGetInventoryById() throws Exception {
        // Arrange
        InventoryResponse response = new InventoryResponse(
                1L,
                10L,
                1L,
                100
        );

        when(inventoryService.getInventoryById(1L))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/v1/inventory/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.productId").value(10))
                .andExpect(jsonPath("$.data.warehouseId").value(1))
                .andExpect(jsonPath("$.data.quantity").value(100));

        verify(inventoryService).getInventoryById(1L);
    }

    @Test
    void shouldGetInventoryByProductAndWarehouse() throws Exception {
        // Arrange
        InventoryResponse response = new InventoryResponse(
                1L,
                10L,
                2L,
                50
        );

        when(inventoryService.getInventoryByProductAndWarehouse(10L, 2L))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/v1/inventory")
                        .param("productId", "10")
                        .param("warehouseId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.productId").value(10))
                .andExpect(jsonPath("$.data.warehouseId").value(2))
                .andExpect(jsonPath("$.data.quantity").value(50));

        verify(inventoryService)
                .getInventoryByProductAndWarehouse(10L, 2L);
    }

    @Test
    void shouldReturnBadRequestWhenProductIdIsMissing() throws Exception {
        mockMvc.perform(get("/api/v1/inventory")
                        .param("warehouseId", "1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }

    @Test
    void shouldReturnBadRequestWhenWarehouseIdIsMissing() throws Exception {
        mockMvc.perform(get("/api/v1/inventory")
                        .param("productId", "1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }
}