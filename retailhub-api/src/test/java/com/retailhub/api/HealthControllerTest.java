package com.retailhub.api;

import com.retailhub.api.config.SecurityTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.http.MediaType;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
@Import(SecurityTestConfig.class)
class HealthControllerTest {

    @Autowired
    private RestTestClient restTestClient;

    @Test
    void shouldReturnHealthStatus() {
        restTestClient.get()
                .uri("/api/v1/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.application").isEqualTo("RetailHub")
                .jsonPath("$.data.status").isEqualTo("UP");
    }

    @Test
    void shouldReturnActuatorHealth() {
        restTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }

    @Test
    void shouldReturnSwaggerApiDocs() {
        restTestClient.get()
                .uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.info.title").isEqualTo("RetailHub API");
    }
    @Test
    void shouldPreserveCorrelationIdFromRequest() {
        restTestClient.get()
                .uri("/api/v1/health")
                .header("X-Correlation-ID", "TEST-123")
                .exchange()
                .expectStatus().isOk()
                .expectHeader()
                .valueEquals("X-Correlation-ID", "TEST-123");
    }

    @Test
    void shouldGenerateCorrelationIdWhenMissing() {
        restTestClient.get()
                .uri("/api/v1/health")
                .exchange()
                .expectStatus().isOk()
                .expectHeader()
                .valueMatches(
                        "X-Correlation-ID",
                        "^[a-f0-9-]{36}$"
                );
    }

    @Test
    void shouldReturnCorrelationIdAndSuccessfulResponse() {
        restTestClient.get()
                .uri("/api/v1/health")
                .header("X-Correlation-ID", "TEST-LOG-123")
                .exchange()
                .expectStatus().isOk()
                .expectHeader()
                .valueEquals("X-Correlation-ID", "TEST-LOG-123")
                .expectBody()
                .jsonPath("$.success").isEqualTo(true);
    }

    @Test
    void shouldReturnStandardizedNotFoundResponse() {
        restTestClient.get()
                .uri("/api/v1/not-found")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.message")
                .isEqualTo("The request could not be processed")
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.path").isEqualTo("/api/v1/not-found")
                .jsonPath("$.timestamp").exists();
    }

    @Test
    void shouldReturnStandardizedValidationError() {
        String requestBody = """
            {
                "name": "",
                "email": "invalid-email"
            }
            """;

        restTestClient.post()
                .uri("/api/v1/validation")
                .header("Content-Type", "application/json")
                .body(requestBody)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.message").value(
                        message -> {
                            org.assertj.core.api.Assertions
                                    .assertThat(message.toString())
                                    .contains("name")
                                    .contains("email");
                        }
                )
                .jsonPath("$.path")
                .isEqualTo("/api/v1/validation")
                .jsonPath("$.timestamp").exists();
    }

    @Test
    void shouldReturnStandardizedBusinessError() {
        restTestClient.get()
                .uri("/api/v1/test-exceptions/business")
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.message")
                .isEqualTo("Product stock is insufficient")
                .jsonPath("$.status").isEqualTo(409)
                .jsonPath("$.error").isEqualTo("Conflict")
                .jsonPath("$.path")
                .isEqualTo("/api/v1/test-exceptions/business")
                .jsonPath("$.timestamp").exists();
    }

    @Test
    void shouldReturnStandardizedResourceNotFoundError() {
        restTestClient.get()
                .uri("/api/v1/test-exceptions/not-found")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.message")
                .isEqualTo("Product with ID 999 was not found")
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.path")
                .isEqualTo("/api/v1/test-exceptions/not-found")
                .jsonPath("$.timestamp").exists();
    }


    @Test
    void shouldReturnGenericResponseForUnexpectedException() {
        restTestClient.get()
                .uri("/api/v1/test-exceptions/unexpected")
                .exchange()
                .expectBody(String.class)
                .consumeWith(result -> {
                    System.out.println("HTTP STATUS: "
                            + result.getStatus());

                    System.out.println("RESPONSE BODY: "
                            + result.getResponseBody());
                });
    }
    @Test
    void shouldCreateProductWhenRequestIsValid() {
        String request = """
            {
                "name": "Laptop Dell",
                "sku": "DELL-001",
                "price": 1500.00,
                "stockQuantity": 10,
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message")
                .isEqualTo("Product request is valid")
                .jsonPath("$.data.name").isEqualTo("Laptop Dell")
                .jsonPath("$.data.sku").isEqualTo("DELL-001");
    }

    @Test
    void shouldRejectProductWhenNameIsBlank() {
        String request = """
            {
                "name": "",
                "sku": "DELL-001",
                "price": 1500.00,
                "stockQuantity": 10,
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.message").value(
                        value -> org.assertj.core.api.Assertions
                                .assertThat(value.toString())
                                .contains("name")
                );
    }

    @Test
    void shouldRejectProductWhenRequiredFieldIsMissing() {
        String request = """
            {
                "sku": "DELL-001",
                "price": 1500.00,
                "stockQuantity": 10,
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void shouldRejectProductWhenPriceIsNull() {
        String request = """
            {
                "name": "Laptop Dell",
                "sku": "DELL-001",
                "price": null,
                "stockQuantity": 10,
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.message").value(
                        value -> org.assertj.core.api.Assertions
                                .assertThat(value.toString())
                                .contains("price")
                );
    }

    @Test
    void shouldRejectProductWhenPriceHasInvalidType() {
        String request = """
            {
                "name": "Laptop Dell",
                "sku": "DELL-001",
                "price": "abc",
                "stockQuantity": 10,
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void shouldRejectProductWhenStockQuantityHasInvalidType() {
        String request = """
            {
                "name": "Laptop Dell",
                "sku": "DELL-001",
                "price": 1500.00,
                "stockQuantity": "ten",
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void shouldRejectMalformedJson() {
        String request = """
            {
                "name: "Laptop Dell",
                "sku": "DELL-001",
                "price": 1500.00,
                "stockQuantity": 10,
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    void shouldNotExposeInternalDetailsForMalformedJson() {
        String request = """
            {
                "name: "Laptop Dell",
                "sku": "DELL-001",
                "price": 1500.00,
                "stockQuantity": 10,
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400)
                .consumeWith(result -> {
                    String response = new String(
                            result.getResponseBody(),
                            java.nio.charset.StandardCharsets.UTF_8
                    );

                    org.assertj.core.api.Assertions.assertThat(response)
                            .doesNotContain("at com.retailhub")
                            .doesNotContain("java.lang.")
                            .doesNotContain("org.springframework")
                            .doesNotContain("SQL");
                });
    }

    @Test
    void shouldReturnAllValidationErrors() {
        String request = """
            {
                "name": "",
                "sku": "",
                "price": null,
                "stockQuantity": -1,
                "categoryId": 0
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.message").value(value -> {
                    String message = value.toString();

                    org.assertj.core.api.Assertions.assertThat(message)
                            .contains("name")
                            .contains("sku")
                            .contains("price")
                            .contains("stockQuantity")
                            .contains("categoryId");
                });
    }

    @Test
    void shouldReturnGenericErrorForInvalidJsonDataType() {
        String request = """
            {
                "name": "Laptop Dell",
                "sku": "DELL-001",
                "price": "abc",
                "stockQuantity": 10,
                "categoryId": 1
            }
            """;

        restTestClient.post()
                .uri("/api/v1/test-products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.message")
                .isEqualTo("Request body is invalid or malformed");
    }
}
