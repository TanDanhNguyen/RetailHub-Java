
package com.retailhub.api.controller;

import com.retailhub.api.dto.request.product.ProductCreateApiRequest;
import com.retailhub.api.dto.request.product.ProductUpdateApiRequest;
import com.retailhub.api.dto.response.PagedResponse;
import com.retailhub.api.response.ApiResponse;
import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.application.dto.request.product.CreateProductRequest;
import com.retailhub.application.dto.request.product.UpdateProductRequest;
import com.retailhub.application.dto.response.product.ProductResponse;
import com.retailhub.application.service.ProductApplicationService;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.common.pagination.SortDirection;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductApplicationService productService;

    public ProductController(
            ProductApplicationService productService
    ) {
        this.productService = productService;
    }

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

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(
            @PathVariable Long id
    ) {
        ProductResponse response = productService.getById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Product retrieved successfully", response)
        );
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ApiResponse<ProductResponse>> getBySku(
            @PathVariable String sku
    ) {
        ProductResponse response = productService.getBySku(sku);

        return ResponseEntity.ok(
                ApiResponse.success("Product retrieved successfully", response)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ProductResponse>>> search(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "DESC") SortDirection sortDirection,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "active", required = false) Boolean active,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id
    ) {
        productService.deactivate(id);

        return ResponseEntity.noContent().build();
    }
}
