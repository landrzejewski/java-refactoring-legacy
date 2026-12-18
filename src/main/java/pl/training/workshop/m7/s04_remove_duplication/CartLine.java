package pl.training.workshop.m7.s04_remove_duplication;

import java.math.BigDecimal;

/** Pozycja koszyka: cena jednostkowa i liczba sztuk. Wspólna dla wszystkich kanałów i wariantów. Nie zmieniaj. */
public record CartLine(String sku, BigDecimal price, int quantity) {
}
