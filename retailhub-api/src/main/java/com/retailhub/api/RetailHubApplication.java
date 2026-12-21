package com.retailhub.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.retailhub")
@ConfigurationPropertiesScan(basePackages = {
        "com.retailhub.api.config",
        "com.retailhub.infrastructure.security.jwt"
})
@EntityScan(
        basePackages = "com.retailhub.infrastructure.persistence.entity"
)

@EnableJpaRepositories(
        basePackages = "com.retailhub.infrastructure.persistence.repository"
)

public class RetailHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                RetailHubApplication.class,
                args
        );
    }
}