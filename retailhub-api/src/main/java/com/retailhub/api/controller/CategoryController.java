
package com.retailhub.api.controller;

import com.retailhub.api.dto.request.category.CategoryCreateApiRequest;
import com.retailhub.api.dto.request.category.CategoryUpdateApiRequest;
import com.retailhub.api.response.ApiResponse;
import com.retailhub.application.dto.request.category.CreateCategoryRequest;
import com.retailhub.application.dto.request.category.UpdateCategoryRequest;
import com.retailhub.application.dto.response.category.CategoryResponse;
import com.retailhub.application.service.CategoryApplicationService;
import com.retailhub.application.dto.query.category.CategorySearchCriteria;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.common.pagination.SortDirection;
import com.retailhub.api.dto.response.PagedResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryApplicationService categoryService;

    public CategoryController(
            CategoryApplicationService categoryService
    ) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CategoryCreateApiRequest request
    ) {
        CategoryResponse response = categoryService.create(
                new CreateCategoryRequest(
                        request.name(),
                        request.description()
                )
        );

        return ResponseEntity
                .created(URI.create("/api/v1/categories/" + response.id()))
                .body(ApiResponse.success(
                        "Category created successfully",
                        response
                ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getById(
            @PathVariable Long id
    ) {
        CategoryResponse response = categoryService.getById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Category retrieved successfully", response)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<CategoryResponse>>> search(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "DESC") SortDirection sortDirection,
            @RequestParam(name = "active", required = false) Boolean active
    ) {
        PageRequest pageRequest = new PageRequest(
                page,
                size,
                sortBy,
                sortDirection
        );

        CategorySearchCriteria criteria = new CategorySearchCriteria(
                pageRequest,
                active
        );

        PageResult<CategoryResponse> result =
                categoryService.search(criteria);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Categories retrieved successfully",
                        PagedResponse.from(result)
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryUpdateApiRequest request
    ) {
        CategoryResponse response = categoryService.update(
                id,
                new UpdateCategoryRequest(
                        request.name(),
                        request.description()
                )
        );

        return ResponseEntity.ok(
                ApiResponse.success("Category updated successfully", response)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id
    ) {
        categoryService.deactivate(id);

        return ResponseEntity.noContent().build();
    }
}
