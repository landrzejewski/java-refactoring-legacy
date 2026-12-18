package pl.training.exercises.m9.ex01_free_shipping_boundary;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: kasa sklepu. Implementuje go {@code ShopApp} w pakiecie wariantu - nie zmieniaj interfejsu
 * ani bezparametrowego konstruktora {@code ShopApp()}.
 */
public interface Checkout {
    OrderSummary summarize(BigDecimal goodsValue, Delivery delivery);

    /** Kwota do komunikatu „Brakuje X zł do darmowej dostawy”; zero, gdy dostawa już jest darmowa. */
    BigDecimal missingForFreeShipping(BigDecimal goodsValue);
}
