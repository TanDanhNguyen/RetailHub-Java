
package com.retailhub.infrastructure.persistence;

import com.retailhub.infrastructure.InfrastructureTestApplication;
import org.flywaydb.core.Flyway;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@ActiveProfiles("test")
class FlywayMigrationIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Test
    void shouldApplyAllDatabaseMigrations() {
        var migrations = flyway.info().applied();

        assertThat(migrations)
                .anyMatch(migration ->
                        "6".equals(migration.getVersion().getVersion())
                                && migration.getState().isApplied()
                );
    }
}
