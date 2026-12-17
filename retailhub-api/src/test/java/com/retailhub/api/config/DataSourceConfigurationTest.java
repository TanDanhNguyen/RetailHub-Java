
package com.retailhub.api.config;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class DataSourceConfigurationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void shouldConfigureHikariDataSource() {
        assertThat(dataSource)
                .isInstanceOf(HikariDataSource.class);

        HikariDataSource hikariDataSource =
                (HikariDataSource) dataSource;

        assertThat(hikariDataSource.getPoolName())
                .isEqualTo("RetailHubHikariPool");

        assertThat(hikariDataSource.getMaximumPoolSize())
                .isEqualTo(10);

        assertThat(hikariDataSource.getMinimumIdle())
                .isEqualTo(2);
    }

    @Test
    void shouldConnectToRetailHubJavaTestDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT DB_NAME()")) {

            assertThat(resultSet.next()).isTrue();

            assertThat(resultSet.getString(1))
                    .isEqualTo("RetailHubJavaTestDb");
        }
    }
}
