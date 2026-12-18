package pl.training.exercises.m6.ex14_shipping_zones_singleton;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: koszt wysyłki w koszyku. Nie zmieniaj. */
public interface ShippingQuote {
    /** Koszt wysyłki na kod pocztowy w formacie {@code NN-NNN}. */
    BigDecimal cost(String postalCode);

    /** Promocja kampanii: darmowa wysyłka do strefy - tylko w TYM koszyku. */
    void freeShippingTo(String zone);
}
