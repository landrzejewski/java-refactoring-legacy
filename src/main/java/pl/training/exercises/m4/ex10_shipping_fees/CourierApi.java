package pl.training.exercises.m4.ex10_shipping_fees;

import java.math.BigDecimal;

/** Cennik kuriera przez sieć: cena netto za paczkę. Bywa niedostępny (wyjątek). Kontrakt - nie zmieniaj. */
public interface CourierApi {
    BigDecimal netPriceFor(BigDecimal weightKg);
}
