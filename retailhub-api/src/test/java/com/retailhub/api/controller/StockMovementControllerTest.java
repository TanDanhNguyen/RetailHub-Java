package com.retailhub.api.controller;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.retailhub.api.dto.request.inventory.AdjustStockApiRequest;
import com.retailhub.api.dto.request.inventory.IssueStockApiRequest;
import com.retailhub.api.dto.request.inventory.ReceiveStockApiRequest;
import com.retailhub.api.exception.GlobalExceptionHandler;
import com.retailhub.application.dto.inventory.AdjustStockCommand;
import com.retailhub.application.dto.inventory.IssueStockCommand;
import com.retailhub.application.dto.inventory.ReceiveStockCommand;
import com.retailhub.application.dto.inventory.StockMovementResponse;
import com.retailhub.application.dto.inventory.StockMovementResult;
import com.retailhub.application.service.inventory.InventoryApplicationService;
import com.retailhub.application.service.inventory.StockMovementService;
import com.retailhub.domain.enums.StockMovementType;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StockMovementController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = StockMovementController.class)
@Import(GlobalExceptionHandler.class)
class StockMovementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .findAndAddModules()
            .build();

    @MockitoBean
    private StockMovementService stockMovementService;

    @MockitoBean
    private InventoryApplicationService inventoryService;

    @Test
    void shouldReceiveStock() throws Exception {
        // Arrange
        StockMovementResult result = createResult(
                1L,
                StockMovementType.IN,
                50,
                50
        );

        when(stockMovementService.receive(any(ReceiveStockCommand.class)))
                .thenReturn(result);

        ReceiveStockApiRequest request = new ReceiveStockApiRequest(
                10L,
                1L,
                50,
                "Initial stock"
        );

        // Act & Assert
        mockMvc.perform(post("/api/v1/stock-movements/receive")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.type").value("IN"))
                .andExpect(jsonPath("$.data.quantityChange").value(50))
                .andExpect(jsonPath("$.data.quantityAfter").value(50));

        verify(stockMovementService).receive(any(ReceiveStockCommand.class));
    }

    @Test
    void shouldIssueStock() throws Exception {
        // Arrange
        StockMovementResult result = createResult(
                2L,
                StockMovementType.OUT,
                -10,
                40
        );

        when(stockMovementService.issue(any(IssueStockCommand.class)))
                .thenReturn(result);

        IssueStockApiRequest request = new IssueStockApiRequest(
                10L,
                1L,
                10,
                "Customer order"
        );

        // Act & Assert
        mockMvc.perform(post("/api/v1/stock-movements/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(2))
                .andExpect(jsonPath("$.data.type").value("OUT"))
                .andExpect(jsonPath("$.data.quantityChange").value(-10))
                .andExpect(jsonPath("$.data.quantityAfter").value(40));

        verify(stockMovementService).issue(any(IssueStockCommand.class));
    }

    @Test
    void shouldAdjustStock() throws Exception {
        // Arrange
        StockMovementResult result = createResult(
                3L,
                StockMovementType.ADJUSTMENT,
                -5,
                35
        );

        when(stockMovementService.adjust(any(AdjustStockCommand.class)))
                .thenReturn(result);

        AdjustStockApiRequest request = new AdjustStockApiRequest(
                10L,
                1L,
                -5,
                "Stock correction"
        );

        // Act & Assert
        mockMvc.perform(post("/api/v1/stock-movements/adjust")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(3))
                .andExpect(jsonPath("$.data.type").value("ADJUSTMENT"))
                .andExpect(jsonPath("$.data.quantityChange").value(-5))
                .andExpect(jsonPath("$.data.quantityAfter").value(35));

        verify(stockMovementService).adjust(any(AdjustStockCommand.class));
    }

    @Test
    void shouldReturnBadRequestWhenReceiveQuantityIsZero() throws Exception {
        String request = """
                {
                    "productId": 10,
                    "warehouseId": 1,
                    "quantity": 0,
                    "reason": "Invalid receive"
                }
                """;

        mockMvc.perform(post("/api/v1/stock-movements/receive")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(stockMovementService);
    }

    @Test
    void shouldReturnBadRequestWhenIssueQuantityIsNegative() throws Exception {
        String request = """
                {
                    "productId": 10,
                    "warehouseId": 1,
                    "quantity": -10,
                    "reason": "Invalid issue"
                }
                """;

        mockMvc.perform(post("/api/v1/stock-movements/issue")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(stockMovementService);
    }

    @Test
    void shouldReturnBadRequestWhenAdjustQuantityChangeIsZero() throws Exception {
        String request = """
                {
                    "productId": 10,
                    "warehouseId": 1,
                    "quantityChange": 0,
                    "reason": "Invalid adjustment"
                }
                """;

        mockMvc.perform(post("/api/v1/stock-movements/adjust")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(stockMovementService);
    }

    @Test
    void shouldGetStockMovementById() throws Exception {
        // Arrange
        StockMovementResponse response = new StockMovementResponse(
                1L,
                10L,
                1L,
                "IN",
                50,
                50,
                "Initial stock",
                Instant.parse("2026-12-22T10:00:00Z")
        );

        when(inventoryService.getStockMovementById(1L))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/v1/stock-movements/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.type").value("IN"))
                .andExpect(jsonPath("$.data.quantityChange").value(50));

        verify(inventoryService).getStockMovementById(1L);
    }

    @Test
    void shouldGetHistoryByProductId() throws Exception {
        StockMovementResponse response = createResponse(1L, "IN", 50, 50);

        when(inventoryService.getStockMovementsByProductId(10L))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/stock-movements")
                        .param("productId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].type").value("IN"));

        verify(inventoryService).getStockMovementsByProductId(10L);
    }

    @Test
    void shouldGetHistoryByWarehouseId() throws Exception {
        StockMovementResponse response = createResponse(2L, "OUT", -10, 40);

        when(inventoryService.getStockMovementsByWarehouseId(1L))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/stock-movements")
                        .param("warehouseId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(2))
                .andExpect(jsonPath("$.data[0].quantityChange").value(-10));

        verify(inventoryService).getStockMovementsByWarehouseId(1L);
    }

    @Test
    void shouldReturnBadRequestWhenHistoryFiltersAreMissing() throws Exception {
        mockMvc.perform(get("/api/v1/stock-movements"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }

    @Test
    void shouldReturnBadRequestWhenBothHistoryFiltersAreProvided() throws Exception {
        mockMvc.perform(get("/api/v1/stock-movements")
                        .param("productId", "10")
                        .param("warehouseId", "1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }

    private StockMovementResult createResult(
            Long id,
            StockMovementType type,
            int quantityChange,
            int quantityAfter
    ) {
        return new StockMovementResult(
                id,
                10L,
                1L,
                type,
                quantityChange,
                quantityAfter,
                "Test movement",
                Instant.parse("2026-12-22T10:00:00Z")
        );
    }

    private StockMovementResponse createResponse(
            Long id,
            String type,
            int quantityChange,
            int quantityAfter
    ) {
        return new StockMovementResponse(
                id,
                10L,
                1L,
                type,
                quantityChange,
                quantityAfter,
                "Test movement",
                Instant.parse("2026-12-22T10:00:00Z")
        );
    }
}