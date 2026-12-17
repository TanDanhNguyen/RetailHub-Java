package com.retailhub.api.controller;

import com.retailhub.api.config.RetailHubProperties;
import com.retailhub.api.dto.response.HealthResponse;
import com.retailhub.api.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "Application health check APIs")
public class HealthController {

    private final RetailHubProperties properties;

    public HealthController(RetailHubProperties properties) {
        this.properties = properties;
    }

    @GetMapping
    @Operation(summary = "Check application health")
    public ApiResponse<HealthResponse> checkHealth() {

        HealthResponse data = new HealthResponse(
                properties.name(),
                "UP",
                properties.version()
        );

        return ApiResponse.success("Request successful", data);
    }
}
