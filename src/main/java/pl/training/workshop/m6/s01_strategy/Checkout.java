package pl.training.workshop.m6.s01_strategy;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: kasa sklepu, przez którą testy rozmawiają z każdym wariantem (start, step1...).
 * Nie zmieniaj go. Metoda dostawy przychodzi z formularza zamówienia przy każdym wywołaniu.
 */
public interface Checkout {
    /** Koszt dostawy wybraną metodą: {@code COURIER}, {@code PARCEL_LOCKER} albo {@code PICKUP}. */
    BigDecimal shippingCost(Order order, String method);

    /** Wartość zamówienia razem z kosztem dostawy. */
    BigDecimal total(Order order, String method);
}
