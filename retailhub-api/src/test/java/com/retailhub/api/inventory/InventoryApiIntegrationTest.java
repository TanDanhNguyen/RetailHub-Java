package com.retailhub.api.inventory;

import com.retailhub.api.RetailHubApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = RetailHubApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventoryApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldLoadApplicationContext() {
        assertThat(mockMvc).isNotNull();
    }
}