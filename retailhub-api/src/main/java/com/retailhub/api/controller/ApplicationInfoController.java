package com.retailhub.api.controller;

import com.retailhub.api.config.RetailHubProperties;
import com.retailhub.api.dto.response.ApplicationInfoResponse;
import com.retailhub.api.response.ApiResponse;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
@RequestMapping("/api/v1/application")
public class ApplicationInfoController {

    private final RetailHubProperties properties;
    private final Environment environment;

    public ApplicationInfoController(
            RetailHubProperties properties,
            Environment environment
    ) {
        this.properties = properties;
        this.environment = environment;
    }

    @GetMapping("/info")
    public ApiResponse<ApplicationInfoResponse> getApplicationInfo() {

        String[] activeProfiles = environment.getActiveProfiles();

        String activeProfile = activeProfiles.length > 0
                ? String.join(",", activeProfiles)
                : String.join(",", environment.getDefaultProfiles());

        ApplicationInfoResponse data = new ApplicationInfoResponse(
                properties.name(),
                properties.version(),
                properties.environment(),
                activeProfile
        );

        return ApiResponse.success(
                "Application information retrieved successfully",
                data
        );
    }
}

