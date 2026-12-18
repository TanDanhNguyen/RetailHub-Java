
package com.retailhub.api.controller;

import com.retailhub.api.config.ProductApiResponseSchema;
import com.retailhub.api.dto.request.product.ProductCreateApiRequest;
import com.retailhub.api.dto.request.product.ProductUpdateApiRequest;
import com.retailhub.api.dto.response.PagedResponse;
import com.retailhub.api.response.ApiErrorResponse;
import com.retailhub.api.response.ApiResponse;
import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.application.dto.request.product.CreateProductRequest;
import com.retailhub.application.dto.request.product.UpdateProductRequest;
import com.retailhub.application.dto.response.product.ProductResponse;
import com.retailhub.application.service.ProductApplicationService;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.common.pagination.SortDirection;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@Tag(
        name = "Products",
        description = "APIs for managing products"
)
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductApplicationService productService;

    public ProductController(
            ProductApplicationService productService
    ) {
        this.productService = productService;
    }

    @Operation(
            summary = "Create a product",
            description = "Creates a new product with the provided information"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Product created successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ProductApiResponseSchema.class
                            )
                    )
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
                    description = "Product SKU already exists",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(
            @Valid @RequestBody ProductCreateApiRequest request
    ) {
        ProductResponse response = productService.create(
                new CreateProductRequest(
                        request.categoryId(),
                        request.sku(),
                        request.name(),
                        request.description(),
                        request.price(),
                        request.currencyCode(),
                        request.stockQuantity()
                )
        );

        return ResponseEntity
                .created(URI.create("/api/v1/products/" + response.id()))
                .body(ApiResponse.success(
                        "Product created successfully",
                        response
                ));
    }

    @Operation(
            summary = "Get product by ID",
            description = "Retrieves a product using its ID"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product retrieved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ProductApiResponseSchema.class
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product not found",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(
            @PathVariable Long id
    ) {
        ProductResponse response = productService.getById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Product retrieved successfully", response)
        );
    }

    @Operation(
            summary = "Get product by SKU",
            description = "Retrieves a product using its unique SKU"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product retrieved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ProductApiResponseSchema.class
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product not found",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ApiResponse<ProductResponse>> getBySku(
            @PathVariable String sku
    ) {
        ProductResponse response = productService.getBySku(sku);

        return ResponseEntity.ok(
                ApiResponse.success("Product retrieved successfully", response)
        );
    }

    @Operation(
            summary = "Search products",
            description = """
                Retrieves products with pagination, sorting and filtering.
                Supports filtering by category, active status and price range.
                """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Products retrieved successfully",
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
    public ResponseEntity<ApiResponse<PagedResponse<ProductResponse>>> search(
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

            @Parameter(description = "Filter by category ID", example = "1")
            @RequestParam(name = "categoryId", required = false) Long categoryId,

            @Parameter(description = "Filter by active status", example = "true")
            @RequestParam(name = "active", required = false) Boolean active,

            @Parameter(description = "Minimum product price", example = "100.00")
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,

            @Parameter(description = "Maximum product price", example = "1000.00")
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice) {

        PageRequest pageRequest = new PageRequest(
                page,
                size,
                sortBy,
                sortDirection
        );

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                pageRequest,
                categoryId,
                active,
                minPrice,
                maxPrice
        );

        PageResult<ProductResponse> result = productService.search(criteria);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Products retrieved successfully",
                        PagedResponse.from(result)
                )
        );
    }

    @Operation(
            summary = "Update a product",
            description = "Updates the information of an existing product"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product updated successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ProductApiResponseSchema.class
                            )
                    )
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
                    description = "Product or category not found",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateApiRequest request
    ) {
        ProductResponse response = productService.update(
                id,
                new UpdateProductRequest(
                        request.categoryId(),
                        request.name(),
                        request.description(),
                        request.price(),
                        request.currencyCode(),
                        request.stockQuantity()
                )
        );

        return ResponseEntity.ok(
                ApiResponse.success("Product updated successfully", response)
        );
    }

    @Operation(
            summary = "Deactivate a product",
            description = "Deactivates a product without physically deleting its database record"
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "204",
                    description = "Product deactivated successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product not found",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id
    ) {
        productService.deactivate(id);

        return ResponseEntity.noContent().build();
    }
}
