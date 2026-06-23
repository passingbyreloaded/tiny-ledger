package com.ledger.domain;

import java.math.BigDecimal;

import static com.ledger.domain.Validations.checkRequired;
import static com.ledger.domain.Validations.checkThat;
import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.UNNECESSARY;

public record Money(BigDecimal amount) {

    private static final int SCALE = 2;

    public Money {
        checkRequired(amount, "amount");
        checkThat(amount.scale() <= SCALE, "Amount must not exceed scale " + SCALE);
        amount = amount.setScale(SCALE, UNNECESSARY);
    }

    public static Money zero() {
        return new Money(ZERO);
    }

    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money subtract(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    public boolean isPositive() {
        return amount.compareTo(ZERO) > 0;
    }

    public boolean isNotLessThan(Money other) {
        return amount.compareTo(other.amount) >= 0;
    }
}
