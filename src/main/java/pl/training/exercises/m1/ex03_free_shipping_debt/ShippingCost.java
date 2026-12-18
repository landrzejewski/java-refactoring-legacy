package pl.training.exercises.m1.ex03_free_shipping_debt;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: koszt dostawy w kasie. Nie zmieniaj go. */
public interface ShippingCost {
    BigDecimal cost(BigDecimal goods);
}
