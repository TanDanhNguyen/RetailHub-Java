package com.retailhub.api.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class RetailHubHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {

        return Health.up()
                .withDetail("application", "RetailHub API")
                .withDetail("module", "retailhub-api")
                .withDetail("status", "Application is running")
                .build();
    }
}