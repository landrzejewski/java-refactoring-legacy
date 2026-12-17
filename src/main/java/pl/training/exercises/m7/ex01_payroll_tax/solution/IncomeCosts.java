package pl.training.exercises.m7.ex01_payroll_tax.solution;

import java.math.BigDecimal;

/** Koszty uzyskania przychodu. Zastępuje parametr {@code boolean commuter}. */
public enum IncomeCosts {
    STANDARD(new BigDecimal("250.00")),
    COMMUTER(new BigDecimal("300.00"));

    private final BigDecimal amount;

    IncomeCosts(BigDecimal amount) {
        this.amount = amount;
    }

    BigDecimal amount() {
        return amount;
    }
}
