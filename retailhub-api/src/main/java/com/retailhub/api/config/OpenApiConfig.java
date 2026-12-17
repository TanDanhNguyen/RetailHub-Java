
package com.retailhub.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI retailHubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("RetailHub API")
                        .description(
                                "Enterprise Retail & Inventory Management API"
                        )
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("RetailHub Development Team")
                                .email("support@retailhub.example")));
    }
}
