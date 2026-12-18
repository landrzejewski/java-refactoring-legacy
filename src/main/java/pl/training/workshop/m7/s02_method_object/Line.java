package pl.training.workshop.m7.s02_method_object;

import java.math.BigDecimal;

/** Pozycja zamówienia. {@code fragile} oznacza towar wymagający specjalnego pakowania. Nie zmieniaj. */
public record Line(String sku, int quantity, BigDecimal unitPrice, boolean fragile) {
}
