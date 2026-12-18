package pl.training.exercises.m3.ex01a_free_shipping;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt ćwiczenia: koszyk i e-mail z potwierdzeniem muszą znać ten sam próg darmowej dostawy.
 * Nie zmieniaj.
 *
 * <p>Reguła: zamówienie za co najmniej 200.00 zł ma darmową dostawę; poniżej dostawa kosztuje 14.99 zł.
 */
public interface CheckoutMessages {
    /** Koszt dostawy pokazany w koszyku. */
    BigDecimal shippingCost(List<BigDecimal> linePrices);

    /** Zdanie o dostawie w e-mailu z potwierdzeniem zamówienia. */
    String confirmationNote(List<BigDecimal> linePrices);
}
