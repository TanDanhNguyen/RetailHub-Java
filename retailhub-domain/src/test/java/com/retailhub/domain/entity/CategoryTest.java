
package com.retailhub.domain.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CategoryTest {

    private Category createValidCategory() {
        return new Category(
                "Electronics",
                "Electronic products"
        );
    }

    @Test
    void shouldCreateCategoryWithValidData() {
        Category category = createValidCategory();

        assertThat(category.getId()).isNull();
        assertThat(category.isPersisted()).isFalse();
        assertThat(category.getName()).isEqualTo("Electronics");
        assertThat(category.getDescription())
                .isEqualTo("Electronic products");
        assertThat(category.isActive()).isTrue();
    }

    @Test
    void shouldTrimCategoryName() {
        Category category = new Category(
                "  Electronics  ",
                null
        );

        assertThat(category.getName()).isEqualTo("Electronics");
    }

    @Test
    void shouldNormalizeBlankDescriptionToNull() {
        Category category = new Category(
                "Electronics",
                "   "
        );

        assertThat(category.getDescription()).isNull();
    }

    @Test
    void shouldRejectNullCategoryName() {
        assertThatThrownBy(() -> new Category(null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category name must not be blank");
    }

    @Test
    void shouldRejectBlankCategoryName() {
        assertThatThrownBy(() -> new Category("   ", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category name must not be blank");
    }

    @Test
    void shouldUpdateCategoryDetails() {
        Category category = createValidCategory();

        category.updateDetails(
                "Computers",
                "Desktop and laptop computers"
        );

        assertThat(category.getName()).isEqualTo("Computers");
        assertThat(category.getDescription())
                .isEqualTo("Desktop and laptop computers");
    }

    @Test
    void shouldRejectBlankNameWhenUpdatingDetails() {
        Category category = createValidCategory();

        assertThatThrownBy(() ->
                category.updateDetails(" ", "Description")
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category name must not be blank");
    }

    @Test
    void shouldNormalizeDescriptionWhenUpdatingDetails() {
        Category category = createValidCategory();

        category.updateDetails("Computers", " ");

        assertThat(category.getDescription()).isNull();
    }

    @Test
    void shouldDeactivateCategory() {
        Category category = createValidCategory();

        category.deactivate();

        assertThat(category.isActive()).isFalse();
    }

    @Test
    void shouldActivateCategory() {
        Category category = createValidCategory();

        category.deactivate();
        category.activate();

        assertThat(category.isActive()).isTrue();
    }
}
