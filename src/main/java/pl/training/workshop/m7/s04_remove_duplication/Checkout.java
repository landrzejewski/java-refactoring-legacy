package pl.training.workshop.m7.s04_remove_duplication;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: kwota do zapłaty za koszyk w jednym kanale sprzedaży. Implementują go
 * {@code WebCheckout}, {@code MobileCheckout} i {@code B2BQuote} w każdym wariancie. Nie zmieniaj.
 */
public interface Checkout {
    /** Kwota do zapłaty z dokładnością do grosza (skala 2). */
    BigDecimal total(List<CartLine> lines);
}
