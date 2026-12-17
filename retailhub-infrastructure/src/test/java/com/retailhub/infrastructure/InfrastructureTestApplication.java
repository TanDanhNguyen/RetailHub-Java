package com.retailhub.infrastructure;

import com.retailhub.infrastructure.config.JpaAuditingConfig;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(basePackages = {
        "com.retailhub.infrastructure.persistence.adapter",
        "com.retailhub.infrastructure.persistence.mapper"
})
@EntityScan(
        basePackages = "com.retailhub.infrastructure.persistence.entity"
)
@EnableJpaRepositories(
        basePackages = "com.retailhub.infrastructure.persistence.repository"
)
@Import(JpaAuditingConfig.class)
public class InfrastructureTestApplication {
}
