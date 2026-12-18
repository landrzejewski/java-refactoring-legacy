package pl.training.exercises.m7.ex04_free_shipping_rule;

import java.math.BigDecimal;

/** Podsumowanie zamówienia przed płatnością. Kontrakt ćwiczenia - nie zmieniaj. */
public interface CheckoutView {
    /** Kwota do zapłaty: towar plus dostawa (skala 2). */
    BigDecimal amountDue(BigDecimal goodsValue);
}
