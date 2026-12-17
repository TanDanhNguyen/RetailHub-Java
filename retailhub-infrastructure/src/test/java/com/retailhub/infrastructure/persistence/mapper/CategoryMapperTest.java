
package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Category;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CategoryMapperTest {

    private CategoryMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CategoryMapper();
    }

    @Test
    void shouldRejectJpaEntityWithoutId() {
        CategoryJpaEntity entity =
                new CategoryJpaEntity(
                        "Electronics",
                        "Electronic devices",
                        true
                );

        assertThatThrownBy(() -> mapper.toDomain(entity))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category ID must be greater than zero");
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void shouldMapDomainToJpaEntity() {
        Category category =
                new Category("Electronics", "Electronic devices");

        CategoryJpaEntity entity = mapper.toJpaEntity(category);

        assertThat(entity.getName()).isEqualTo("Electronics");
        assertThat(entity.getDescription())
                .isEqualTo("Electronic devices");
        assertThat(entity.isActive()).isTrue();
    }

    @Test
    void shouldReturnNullWhenDomainIsNull() {
        assertThat(mapper.toJpaEntity(null)).isNull();
    }

    @Test
    void shouldUpdateExistingJpaEntity() {
        Category category =
                new Category("Computers", "Computer products");

        CategoryJpaEntity entity =
                new CategoryJpaEntity(
                        "Old name",
                        "Old description",
                        false
                );

        mapper.updateJpaEntity(category, entity);

        assertThat(entity.getName()).isEqualTo("Computers");
        assertThat(entity.getDescription())
                .isEqualTo("Computer products");
        assertThat(entity.isActive()).isTrue();
    }

    @Test
    void shouldRejectNullArgumentsWhenUpdating() {
        Category category = new Category("Electronics", null);
        CategoryJpaEntity entity =
                new CategoryJpaEntity("Electronics", null, true);

        assertThatThrownBy(
                () -> mapper.updateJpaEntity(null, entity)
        )
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(
                () -> mapper.updateJpaEntity(category, null)
        )
                .isInstanceOf(IllegalArgumentException.class);
    }
}
