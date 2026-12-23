
package com.retailhub.domain.entity;

import com.retailhub.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    private Product createValidProduct() {
        return new Product(
                1L,
                "SKU-001",
                "Laptop",
                "Business laptop",
                createPrice("1500.00")
        );
    }

    // Constructor tests

    @Test
    void shouldCreateProductWithValidData() {
        Product product = createValidProduct();

        assertThat(product.getId()).isNull();
        assertThat(product.isPersisted()).isFalse();
        assertThat(product.getCategoryId()).isEqualTo(1L);
        assertThat(product.getSku()).isEqualTo("SKU-001");
        assertThat(product.getName()).isEqualTo("Laptop");
        assertThat(product.getDescription()).isEqualTo("Business laptop");
        assertThat(product.getPrice().amount()).isEqualByComparingTo("1500.00");
        assertThat(product.isActive()).isTrue();
    }

    @Test
    void shouldTrimSkuAndName() {
        Product product = new Product(
                1L,
                "  SKU-001  ",
                "  Laptop  ",
                null,
                createPrice("1500.00")
        );

        assertThat(product.getSku()).isEqualTo("SKU-001");
        assertThat(product.getName()).isEqualTo("Laptop");
    }

    @Test
    void shouldNormalizeBlankDescriptionToNull() {
        Product product = new Product(
                1L,
                "SKU-001",
                "Laptop",
                "   ",
                createPrice("1500.00")
        );

        assertThat(product.getDescription()).isNull();
    }

    @Test
    void shouldRejectNullCategoryId() {
        assertThatThrownBy(() -> new Product(
                null, "SKU-001", "Laptop", null,
                createPrice("1500.00")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category ID must be greater than zero");
    }

    @Test
    void shouldRejectInvalidCategoryId() {
        assertThatThrownBy(() -> new Product(
                0L, "SKU-001", "Laptop", null,
                createPrice("1500.00")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category ID must be greater than zero");

        assertThatThrownBy(() -> new Product(
                -1L, "SKU-001", "Laptop", null,
                createPrice("1500.00")
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectBlankSku() {
        assertThatThrownBy(() -> new Product(
                1L, "  ", "Laptop", null,
                createPrice("1500.00")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("SKU must not be blank");
    }

    @Test
    void shouldRejectBlankName() {
        assertThatThrownBy(() -> new Product(
                1L, "SKU-001", "  ", null,
                createPrice("1500.00")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product name must not be blank");
    }

    @Test
    void shouldRejectNullPrice() {
        assertThatThrownBy(() -> new Product(
                1L, "SKU-001", "Laptop", null, null
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product price must be greater than zero");
    }

    @Test
    void shouldRejectZeroOrNegativePrice() {
        assertThatThrownBy(() -> new Product(
                1L, "SKU-001", "Laptop", null,
                Money.of(BigDecimal.ZERO, "USD")
        ))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Product(
                1L, "SKU-001", "Laptop", null,
                createPrice("-1.00")
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // Update details tests

    @Test
    void shouldUpdateProductDetails() {
        Product product = createValidProduct();

        product.updateDetails("Desktop", "Gaming desktop");

        assertThat(product.getName()).isEqualTo("Desktop");
        assertThat(product.getDescription()).isEqualTo("Gaming desktop");
    }

    @Test
    void shouldRejectBlankNameWhenUpdatingDetails() {
        Product product = createValidProduct();

        assertThatThrownBy(() -> product.updateDetails(" ", "Description"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product name must not be blank");
    }

    // Price tests

    @Test
    void shouldChangePrice() {
        Product product = createValidProduct();

        product.changePrice(createPrice("2000.00"));

        assertThat(product.getPrice().amount()).isEqualByComparingTo("2000.00");
    }

    @Test
    void shouldRejectInvalidPriceWhenChangingPrice() {
        Product product = createValidProduct();

        assertThatThrownBy(() -> product.changePrice(Money.of(BigDecimal.ZERO, "USD")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product price must be greater than zero");
    }

    // Category tests

    @Test
    void shouldChangeCategory() {
        Product product = createValidProduct();

        product.changeCategory(2L);

        assertThat(product.getCategoryId()).isEqualTo(2L);
    }

    @Test
    void shouldRejectInvalidCategoryWhenChangingCategory() {
        Product product = createValidProduct();

        assertThatThrownBy(() -> product.changeCategory(0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category ID must be greater than zero");
    }

    // Activation tests

    @Test
    void shouldDeactivateProduct() {
        Product product = createValidProduct();

        product.deactivate();

        assertThat(product.isActive()).isFalse();
    }

    @Test
    void shouldActivateProduct() {
        Product product = createValidProduct();

        product.deactivate();
        product.activate();

        assertThat(product.isActive()).isTrue();
    }

    @Test
    void shouldRejectZeroPrice() {
        assertThatThrownBy(() -> new Product(
                1L,
                "SKU-001",
                "Laptop",
                null,
                Money.of(BigDecimal.ZERO, "USD")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product price must be greater than zero");
    }

    @Test
    void shouldAcceptDifferentCurrenciesAsProductPrice() {
        Product product = new Product(
                1L,
                "SKU-001",
                "Laptop",
                null,
                Money.of(new BigDecimal("1000000"), "VND")
        );

        assertThat(product.getPrice().currency().getCurrencyCode())
                .isEqualTo("VND");
    }

    private Money createPrice(String amount) {
        return Money.of(new BigDecimal(amount), "USD");
    }
}
