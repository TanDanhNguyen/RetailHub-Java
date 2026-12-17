
package com.retailhub.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void shouldCreateMoneyWithValidData() {
        Money money = Money.of(
                new BigDecimal("1500.00"),
                "USD"
        );

        assertThat(money.amount())
                .isEqualByComparingTo("1500.00");
        assertThat(money.currency())
                .isEqualTo(Currency.getInstance("USD"));
    }

    @Test
    void shouldNormalizeAmountToCurrencyPrecision() {
        Money usd = Money.of(new BigDecimal("10"), "USD");
        Money vnd = Money.of(new BigDecimal("10000"), "VND");

        assertThat(usd.amount().scale()).isEqualTo(2);
        assertThat(vnd.amount().scale()).isZero();
    }

    @Test
    void shouldRejectNullAmount() {
        assertThatThrownBy(() -> Money.of(null, "USD"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Money amount must not be null");
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThatThrownBy(() ->
                new Money(new BigDecimal("100.00"), null)
        )
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Currency must not be null");
    }

    @Test
    void shouldRejectBlankCurrencyCode() {
        assertThatThrownBy(() ->
                Money.of(new BigDecimal("100.00"), " ")
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Currency code must not be blank");
    }

    @Test
    void shouldRejectUnknownCurrencyCode() {
        assertThatThrownBy(() ->
                Money.of(new BigDecimal("100.00"), "XXX_INVALID")
        )
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectAmountWithExcessPrecision() {
        assertThatThrownBy(() ->
                Money.of(new BigDecimal("10.123"), "USD")
        )
                .isInstanceOf(ArithmeticException.class);
    }

    @Test
    void shouldAddMoneyWithSameCurrency() {
        Money first = Money.of(new BigDecimal("100.00"), "USD");
        Money second = Money.of(new BigDecimal("50.00"), "USD");

        Money result = first.add(second);

        assertThat(result.amount()).isEqualByComparingTo("150.00");
        assertThat(result.currency()).isEqualTo(first.currency());
    }

    @Test
    void shouldSubtractMoneyWithSameCurrency() {
        Money first = Money.of(new BigDecimal("100.00"), "USD");
        Money second = Money.of(new BigDecimal("30.00"), "USD");

        Money result = first.subtract(second);

        assertThat(result.amount()).isEqualByComparingTo("70.00");
    }

    @Test
    void shouldAllowNegativeResultWhenSubtracting() {
        Money first = Money.of(new BigDecimal("30.00"), "USD");
        Money second = Money.of(new BigDecimal("50.00"), "USD");

        Money result = first.subtract(second);

        assertThat(result.amount()).isEqualByComparingTo("-20.00");
    }

    @Test
    void shouldRejectAdditionWithDifferentCurrencies() {
        Money usd = Money.of(new BigDecimal("100.00"), "USD");
        Money vnd = Money.of(new BigDecimal("100000"), "VND");

        assertThatThrownBy(() -> usd.add(vnd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot operate on different currencies");
    }

    @Test
    void shouldRejectSubtractionWithDifferentCurrencies() {
        Money usd = Money.of(new BigDecimal("100.00"), "USD");
        Money vnd = Money.of(new BigDecimal("100000"), "VND");

        assertThatThrownBy(() -> usd.subtract(vnd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot operate on different currencies");
    }

    @Test
    void shouldCompareMoneyWithSameCurrency() {
        Money first = Money.of(new BigDecimal("100.00"), "USD");
        Money second = Money.of(new BigDecimal("150.00"), "USD");

        assertThat(first.compareTo(second)).isNegative();
        assertThat(second.compareTo(first)).isPositive();
        assertThat(first.compareTo(first)).isZero();
    }

    @Test
    void shouldRejectComparisonWithDifferentCurrencies() {
        Money usd = Money.of(new BigDecimal("100.00"), "USD");
        Money vnd = Money.of(new BigDecimal("100000"), "VND");

        assertThatThrownBy(() -> usd.compareTo(vnd))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldIdentifyPositiveMoney() {
        Money money = Money.of(new BigDecimal("100.00"), "USD");

        assertThat(money.isPositive()).isTrue();
        assertThat(money.isZero()).isFalse();
    }

    @Test
    void shouldIdentifyZeroMoney() {
        Money money = Money.of(BigDecimal.ZERO, "USD");

        assertThat(money.isPositive()).isFalse();
        assertThat(money.isZero()).isTrue();
    }

    @Test
    void shouldBeImmutableWhenAddingMoney() {
        Money original = Money.of(new BigDecimal("100.00"), "USD");
        Money result = original.add(
                Money.of(new BigDecimal("50.00"), "USD")
        );

        assertThat(original.amount()).isEqualByComparingTo("100.00");
        assertThat(result.amount()).isEqualByComparingTo("150.00");
    }
}
