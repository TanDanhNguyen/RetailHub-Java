
package com.retailhub.api.controller;

import com.retailhub.application.dto.response.category.CategoryResponse;
import com.retailhub.application.dto.query.category.CategorySearchCriteria;
import com.retailhub.application.service.CategoryApplicationService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryApplicationService categoryService;

    @Test
    void shouldReturnCategoriesWithDefaultPagination() throws Exception {

        CategoryResponse category = new CategoryResponse(
                1L,
                "Electronics",
                "Electronic products",
                true
        );

        PageResult<CategoryResponse> pageResult = new PageResult<>(
                List.of(category),
                0,
                10,
                1,
                1
        );

        when(categoryService.search(any(CategorySearchCriteria.class)))
                .thenReturn(pageResult);

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Categories retrieved successfully"))
                .andExpect(jsonPath("$.data.content[0].id").value(1))
                .andExpect(jsonPath("$.data.content[0].name")
                        .value("Electronics"))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.totalPages").value(1))
                .andExpect(jsonPath("$.data.first").value(true))
                .andExpect(jsonPath("$.data.last").value(true));

        verify(categoryService).search(
                new CategorySearchCriteria(
                        PageRequest.defaultRequest(),
                        null
                )
        );
    }

    @Test
    void shouldSearchCategoriesWithActiveFilterAndSorting()
            throws Exception {

        CategoryResponse category = new CategoryResponse(
                2L,
                "Fashion",
                "Fashion products",
                true
        );

        PageResult<CategoryResponse> pageResult = new PageResult<>(
                List.of(category),
                1,
                5,
                6,
                2
        );

        when(categoryService.search(any(CategorySearchCriteria.class)))
                .thenReturn(pageResult);

        mockMvc.perform(
                        get("/api/v1/categories")
                                .param("page", "1")
                                .param("size", "5")
                                .param("sortBy", "name")
                                .param("sortDirection", "ASC")
                                .param("active", "true")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].id").value(2))
                .andExpect(jsonPath("$.data.content[0].name")
                        .value("Fashion"))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(5))
                .andExpect(jsonPath("$.data.totalElements").value(6))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.first").value(false))
                .andExpect(jsonPath("$.data.last").value(true));

        verify(categoryService).search(
                new CategorySearchCriteria(
                        new PageRequest(
                                1,
                                5,
                                "name",
                                SortDirection.ASC
                        ),
                        true
                )
        );
    }
}
