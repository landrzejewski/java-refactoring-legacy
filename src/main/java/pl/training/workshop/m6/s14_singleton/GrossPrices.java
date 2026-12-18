package pl.training.workshop.m6.s14_singleton;

import java.math.BigDecimal;

/** Cena brutto produktu. Implementuje ją {@code PriceCalculator} w każdym wariancie. Kontrakt - nie zmieniaj. */
public interface GrossPrices {
    BigDecimal grossPrice(String category, BigDecimal net);
}
