
package com.retailhub.api.controller;

import com.retailhub.api.dto.request.CreateProductRequest;
import com.retailhub.api.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("test")
@RequestMapping("/api/v1/test-products")
class ProductValidationTestController {

    @PostMapping
    public ApiResponse<CreateProductRequest> createProduct(
            @Valid @RequestBody CreateProductRequest request
    ) {
        return ApiResponse.success(
                "Product request is valid",
                request
        );
    }
}
