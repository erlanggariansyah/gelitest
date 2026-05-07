package com.geli.test.domain.valueobject;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal amount) {
    public Money {
        Objects.requireNonNull(amount, "Amount cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Price cannot be negative");
    }

    public Money add(Money other) {
        return new Money(this.amount.add(other.amount));
    }
}
