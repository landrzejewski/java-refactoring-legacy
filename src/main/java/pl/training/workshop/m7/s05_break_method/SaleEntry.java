package pl.training.workshop.m7.s05_break_method;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Wpis z kasy: sprzedany SKU, moment sprzedaży, liczba sztuk i kwota. Wpisy przychodzą z różnych kas,
 * więc bywają niepełne ({@code null}, pusty SKU, zero sztuk). Wspólny dla wariantów - nie zmieniaj.
 */
public record SaleEntry(String sku, LocalDateTime soldAt, int quantity, BigDecimal amount) {
}
