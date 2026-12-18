package pl.training.exercises.m8.ex01a_tax_engine;

import java.math.BigDecimal;

/** Kwota z walutą - typ docelowy, w którym system ma liczyć pieniądze. */
public record Money(BigDecimal amount, String currency) {
    public static Money pln(BigDecimal amount) {
        return new Money(amount, "PLN");
    }
}
