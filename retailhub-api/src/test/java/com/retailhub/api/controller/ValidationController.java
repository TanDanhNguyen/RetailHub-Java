
package com.retailhub.api.controller;

import com.retailhub.api.dto.request.ValidationRequest;
import com.retailhub.api.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/validation")
public class ValidationController {

    @PostMapping
    public ApiResponse<Map<String, String>> validate(
            @Valid @RequestBody ValidationRequest request
    ) {
        return ApiResponse.success(
                "Validation successful",
                Map.of(
                        "name", request.name(),
                        "email", request.email()
                )
        );
    }
}
