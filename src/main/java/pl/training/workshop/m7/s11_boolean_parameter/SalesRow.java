package pl.training.workshop.m7.s11_boolean_parameter;

import java.math.BigDecimal;

/** Wiersz raportu sprzedaży: produkt, liczba sztuk i przychód. Nie zmieniaj. */
public record SalesRow(String sku, int quantity, BigDecimal revenue) {
}
