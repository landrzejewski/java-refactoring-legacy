package pl.training.workshop.m1.s01_legacy_definition;

import java.math.BigDecimal;

/** Pozycja koszyka: cena netto za sztukę i liczba sztuk. Typ wspólny dla wszystkich wariantów sceny. */
public record CartLine(String sku, BigDecimal netPrice, int qty) {
}
