package pl.training.exercises.m7.ex01_payroll_tax.solution;

import java.math.BigDecimal;

/** Sposób rozliczenia. Zastępuje parametr {@code boolean jointFiling}. */
public enum Filing {
    INDIVIDUAL(new BigDecimal("10000")),
    JOINT(new BigDecimal("20000"));

    private final BigDecimal taxThreshold;

    Filing(BigDecimal taxThreshold) {
        this.taxThreshold = taxThreshold;
    }

    BigDecimal taxThreshold() {
        return taxThreshold;
    }
}
