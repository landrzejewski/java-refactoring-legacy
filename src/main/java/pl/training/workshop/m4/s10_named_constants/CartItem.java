package pl.training.workshop.m4.s10_named_constants;

import java.math.BigDecimal;

/** Pozycja koszyka: produkt, liczba sztuk, cena jednostkowa. Kontrakt sceny - nie zmieniaj. */
public record CartItem(String sku, int quantity, BigDecimal unitPrice) {
}
