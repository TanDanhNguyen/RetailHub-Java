
package com.retailhub.domain.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

public record Money(
        BigDecimal amount,
        Currency currency
) implements Comparable<Money> {

    public Money {
        Objects.requireNonNull(amount, "Money amount must not be null");
        Objects.requireNonNull(currency, "Currency must not be null");

        int fractionDigits = currency.getDefaultFractionDigits();

        if (fractionDigits < 0) {
            throw new IllegalArgumentException(
                    "Unsupported currency precision: " + currency
            );
        }

        amount = amount.setScale(
                fractionDigits,
                RoundingMode.UNNECESSARY
        );
    }

    public static Money of(BigDecimal amount, String currencyCode) {
        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Currency code must not be blank"
            );
        }

        Currency currency = Currency.getInstance(
                currencyCode.trim().toUpperCase()
        );

        return new Money(amount, currency);
    }

    public Money add(Money other) {
        validateSameCurrency(other);

        return new Money(
                amount.add(other.amount),
                currency
        );
    }

    public Money subtract(Money other) {
        validateSameCurrency(other);

        return new Money(
                amount.subtract(other.amount),
                currency
        );
    }
    public Money multiply(int multiplier) {
        return new Money(
                amount.multiply(BigDecimal.valueOf(multiplier)),
                currency
        );
    }


    public boolean isPositive() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    @Override
    public int compareTo(Money other) {
        validateSameCurrency(other);

        return amount.compareTo(other.amount);
    }

    private void validateSameCurrency(Money other) {
        Objects.requireNonNull(other, "Money must not be null");

        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Cannot operate on different currencies: "
                            + currency.getCurrencyCode()
                            + " and "
                            + other.currency.getCurrencyCode()
            );
        }
    }
}
