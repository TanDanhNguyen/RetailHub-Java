package com.retailhub.api.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CreateProductRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldPassWhenRequestIsValid() {
        var request = new CreateProductRequest(
                "Laptop",
                "LAPTOP-001",
                new BigDecimal("1500.00"),
                10,
                1L
        );

        var violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void shouldFailWhenNameIsBlank() {
        var request = new CreateProductRequest(
                "   ",
                "LAPTOP-001",
                new BigDecimal("1500.00"),
                10,
                1L
        );

        var violations = validator.validate(request);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("name"));
    }

    @Test
    void shouldFailWhenPriceIsZero() {
        var request = new CreateProductRequest(
                "Laptop",
                "LAPTOP-001",
                BigDecimal.ZERO,
                10,
                1L
        );

        var violations = validator.validate(request);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("price"));
    }

    @Test
    void shouldFailWhenStockQuantityIsNegative() {
        var request = new CreateProductRequest(
                "Laptop",
                "LAPTOP-001",
                new BigDecimal("1500.00"),
                -1,
                1L
        );

        var violations = validator.validate(request);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("stockQuantity"));
    }

    @Test
    void shouldFailWhenCategoryIdIsZero() {
        var request = new CreateProductRequest(
                "Laptop",
                "LAPTOP-001",
                new BigDecimal("1500.00"),
                10,
                0L
        );

        var violations = validator.validate(request);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("categoryId"));
    }
}
