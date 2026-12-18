package pl.training.exercises.m4.ex10_shipping_fees;

import java.math.BigDecimal;

/** Opłata za dostawę brutto i opis dla klienta. Kontrakt - nie zmieniaj. */
public record FeeQuote(BigDecimal gross, String note) {
}
