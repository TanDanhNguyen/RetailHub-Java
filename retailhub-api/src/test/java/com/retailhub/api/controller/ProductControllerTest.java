
package com.retailhub.api.controller;

import com.retailhub.application.dto.response.product.ProductResponse;
import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.application.service.ProductApplicationService;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.common.pagination.SortDirection;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import org.mockito.ArgumentCaptor;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductApplicationService productService;

    @Test
    void shouldReturnProductsWithDefaultPagination() throws Exception {
        // Arrange
        ProductResponse product = new ProductResponse(
                1L,
                1L,
                "SKU-001",
                "Laptop",
                "Business laptop",
                new BigDecimal("1500.00"),
                "USD",
                10,
                true
        );

        PageResult<ProductResponse> pageResult = new PageResult<>(
                List.of(product),
                0,
                10,
                1,
                1
        );

        when(productService.search(any(ProductSearchCriteria.class)))
                .thenReturn(pageResult);

        // Act & Assert
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].sku").value("SKU-001"))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.totalPages").value(1))
                .andExpect(jsonPath("$.data.first").value(true))
                .andExpect(jsonPath("$.data.last").value(true));

        // Verify criteria
        ArgumentCaptor<ProductSearchCriteria> captor =
                ArgumentCaptor.forClass(ProductSearchCriteria.class);

        verify(productService).search(captor.capture());

        ProductSearchCriteria actual = captor.getValue();

        assertThat(actual.pageRequest().page()).isZero();
        assertThat(actual.pageRequest().size()).isEqualTo(10);
        assertThat(actual.pageRequest().sortBy()).isEqualTo("createdAt");
        assertThat(actual.pageRequest().sortDirection())
                .isEqualTo(SortDirection.DESC);

        assertThat(actual.categoryId()).isNull();
        assertThat(actual.active()).isNull();
        assertThat(actual.minPrice()).isNull();
        assertThat(actual.maxPrice()).isNull();
    }

    @Test
    void shouldSearchProductsWithFiltersAndSorting() throws Exception {
        // Arrange
        ProductResponse product = new ProductResponse(
                2L,
                1L,
                "SKU-002",
                "Monitor",
                "Gaming monitor",
                new BigDecimal("500.00"),
                "USD",
                5,
                true
        );

        PageResult<ProductResponse> pageResult = new PageResult<>(
                List.of(product),
                1,
                5,
                6,
                2
        );

        when(productService.search(any(ProductSearchCriteria.class)))
                .thenReturn(pageResult);

        // Act & Assert
        mockMvc.perform(get("/api/v1/products")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "name")
                        .param("sortDirection", "ASC")
                        .param("categoryId", "1")
                        .param("active", "true")
                        .param("minPrice", "100.00")
                        .param("maxPrice", "1000.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(5))
                .andExpect(jsonPath("$.data.totalElements").value(6))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0].name").value("Monitor"));

        // Verify criteria
        ArgumentCaptor<ProductSearchCriteria> captor =
                ArgumentCaptor.forClass(ProductSearchCriteria.class);

        verify(productService).search(captor.capture());

        ProductSearchCriteria actual = captor.getValue();

        assertThat(actual.pageRequest().page()).isEqualTo(1);
        assertThat(actual.pageRequest().size()).isEqualTo(5);
        assertThat(actual.pageRequest().sortBy()).isEqualTo("name");
        assertThat(actual.pageRequest().sortDirection())
                .isEqualTo(SortDirection.ASC);

        assertThat(actual.categoryId()).isEqualTo(1L);
        assertThat(actual.active()).isTrue();
        assertThat(actual.minPrice())
                .isEqualByComparingTo("100.00");
        assertThat(actual.maxPrice())
                .isEqualByComparingTo("1000.00");
    }
}
