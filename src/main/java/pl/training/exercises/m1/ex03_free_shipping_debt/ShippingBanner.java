package pl.training.exercises.m1.ex03_free_shipping_debt;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: komunikat o darmowej dostawie w koszyku. Nie zmieniaj go. */
public interface ShippingBanner {
    String message(BigDecimal goods);
}
