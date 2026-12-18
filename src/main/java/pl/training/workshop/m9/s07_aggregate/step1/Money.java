package pl.training.workshop.m9.s07_aggregate.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Kwota (obiekt wartości): porównywana według zawartości, niezmienna. */
record Money(BigDecimal amount) {
    static final Money ZERO = new Money(BigDecimal.ZERO);

    Money {
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    Money times(int quantity) {
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)));
    }

    boolean isGreaterThan(Money other) {
        return amount.compareTo(other.amount) > 0;
    }
}
