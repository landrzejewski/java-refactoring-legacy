package pl.training.workshop.m2.s05_test_doubles;

import java.math.BigDecimal;

/** Pozycja koszyka z ceną netto. Nie zmieniaj. */
public record CartLine(String sku, int quantity, BigDecimal unitNet) {
}
