
package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Product;
import com.retailhub.domain.valueobject.Money;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;
import com.retailhub.infrastructure.persistence.entity.ProductJpaEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductMapperTest {

    private ProductMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ProductMapper();
    }

    @Test
    void shouldRejectJpaEntityWithoutId() {
        CategoryJpaEntity category =
                new CategoryJpaEntity(
                        "Electronics",
                        "Electronic devices",
                        true
                );

        ProductJpaEntity entity =
                new ProductJpaEntity(
                        category,
                        "SKU-001",
                        "Laptop",
                        "Business laptop",
                        new BigDecimal("1500.00"),
                        "USD",
                        10,
                        true
                );

        assertThatThrownBy(() -> mapper.toDomain(entity))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product ID must be greater than zero");
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void shouldMapDomainToJpaEntity() {
        Product product = new Product(
                1L,
                "SKU-001",
                "Laptop",
                "Business laptop",
                Money.of(new BigDecimal("1500.00"), "USD"),
                10
        );

        CategoryJpaEntity category =
                new CategoryJpaEntity(
                        "Electronics",
                        "Electronic devices",
                        true
                );

        ProductJpaEntity entity =
                mapper.toJpaEntity(product, category);

        assertThat(entity.getCategory()).isSameAs(category);
        assertThat(entity.getSku()).isEqualTo("SKU-001");
        assertThat(entity.getName()).isEqualTo("Laptop");
        assertThat(entity.getPrice())
                .isEqualByComparingTo("1500.00");
        assertThat(entity.getCurrencyCode()).isEqualTo("USD");
        assertThat(entity.getStockQuantity()).isEqualTo(10);
        assertThat(entity.isActive()).isTrue();
    }

    @Test
    void shouldRejectNullArgumentsWhenMappingToJpaEntity() {
        Product product = new Product(
                1L,
                "SKU-001",
                "Laptop",
                null,
                Money.of(new BigDecimal("1500.00"), "USD"),
                10
        );

        CategoryJpaEntity category =
                new CategoryJpaEntity("Electronics", null, true);

        assertThatThrownBy(
                () -> mapper.toJpaEntity(null, category)
        )
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(
                () -> mapper.toJpaEntity(product, null)
        )
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldUpdateExistingJpaEntity() {
        Product product = new Product(
                1L,
                "SKU-001",
                "Updated laptop",
                "Updated description",
                Money.of(new BigDecimal("2000.00"), "USD"),
                20
        );

        CategoryJpaEntity category =
                new CategoryJpaEntity("Computers", null, true);

        ProductJpaEntity entity =
                new ProductJpaEntity(
                        category,
                        "SKU-001",
                        "Old laptop",
                        null,
                        new BigDecimal("1500.00"),
                        "USD",
                        10,
                        false
                );

        mapper.updateJpaEntity(product, entity, category);

        assertThat(entity.getName()).isEqualTo("Updated laptop");
        assertThat(entity.getDescription())
                .isEqualTo("Updated description");
        assertThat(entity.getPrice())
                .isEqualByComparingTo("2000.00");
        assertThat(entity.getStockQuantity()).isEqualTo(20);
        assertThat(entity.isActive()).isTrue();
        assertThat(entity.getCategory()).isSameAs(category);
    }

    @Test
    void shouldRejectNullArgumentsWhenUpdating() {
        Product product = new Product(
                1L,
                "SKU-001",
                "Laptop",
                null,
                Money.of(new BigDecimal("1500.00"), "USD"),
                10
        );

        CategoryJpaEntity category =
                new CategoryJpaEntity("Electronics", null, true);

        ProductJpaEntity entity =
                new ProductJpaEntity(
                        category,
                        "SKU-001",
                        "Laptop",
                        null,
                        new BigDecimal("1500.00"),
                        "USD",
                        10,
                        true
                );

        assertThatThrownBy(
                () -> mapper.updateJpaEntity(null, entity, category)
        )
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(
                () -> mapper.updateJpaEntity(product, null, category)
        )
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(
                () -> mapper.updateJpaEntity(product, entity, null)
        )
                .isInstanceOf(IllegalArgumentException.class);
    }
}
