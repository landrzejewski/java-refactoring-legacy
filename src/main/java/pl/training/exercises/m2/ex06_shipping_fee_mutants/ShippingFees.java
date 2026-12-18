package pl.training.exercises.m2.ex06_shipping_fee_mutants;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: opłata za dostawę według wartości zamówienia i wagi. Nie zmieniaj. */
public interface ShippingFees {
    BigDecimal fee(BigDecimal orderValue, double weightKg);
}
