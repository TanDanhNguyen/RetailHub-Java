
package com.retailhub.api.controller;

import com.retailhub.api.dto.request.category.CategoryCreateApiRequest;
import com.retailhub.api.dto.request.category.CategoryUpdateApiRequest;
import com.retailhub.api.response.ApiErrorResponse;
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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@Tag(
        name = "Categories",
        description = "APIs for managing product categories"
)
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryApplicationService categoryService;

    public CategoryController(
            CategoryApplicationService categoryService
    ) {
        this.categoryService = categoryService;
    }

    @Operation(
            summary = "Create a category",
            description = "Creates a new product category"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Category created successfully",
                    useReturnTypeSchema = true
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Category name already exists",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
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

    @Operation(
            summary = "Get category by ID",
            description = "Retrieves a product category using its ID"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Category retrieved successfully",
                    useReturnTypeSchema = true
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Category not found",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getById(
            @PathVariable Long id
    ) {
        CategoryResponse response = categoryService.getById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Category retrieved successfully", response)
        );
    }

    @Operation(
            summary = "Search categories",
            description = """
                Retrieves categories with pagination, sorting and filtering.
                Supports filtering by active status.
                """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Categories retrieved successfully",
                    useReturnTypeSchema = true
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid search parameters",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<CategoryResponse>>> search(

            @Parameter(description = "Zero-based page number", example = "0")
            @RequestParam(name = "page", defaultValue = "0") int page,

            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(name = "size", defaultValue = "10") int size,

            @Parameter(
                    description = "Field used for sorting",
                    example = "createdAt"
            )
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,

            @Parameter(
                    description = "Sorting direction: ASC or DESC",
                    example = "DESC"
            )
            @RequestParam(name = "sortDirection", defaultValue = "DESC")
            SortDirection sortDirection,

            @Parameter(description = "Filter by active status", example = "true")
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

    @Operation(
            summary = "Update a category",
            description = "Updates the information of an existing product category"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Category updated successfully",
                    useReturnTypeSchema = true
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Category not found",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Category name already exists",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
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

    @Operation(
            summary = "Deactivate a category",
            description = "Deactivates a category without physically deleting its database record"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "204",
                    description = "Category deactivated successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Category not found",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id
    ) {
        categoryService.deactivate(id);

        return ResponseEntity.noContent().build();
    }
}
