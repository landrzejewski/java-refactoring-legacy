package pl.training.workshop.m2.s06_coverage_mutation;

import java.math.BigDecimal;

/** Kontrakt sceny: zwrot za towar po danej liczbie dni. Nie zmieniaj. */
public interface RefundRules {
    BigDecimal refund(int daysSincePurchase, BigDecimal paid);
}
