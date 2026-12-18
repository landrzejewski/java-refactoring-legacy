package pl.training.exercises.m6.ex13_return_lines;

import java.math.BigDecimal;

/** Pozycja zwracana przez klienta: SKU, liczba sztuk i cena jednostkowa z zamówienia. */
public record ReturnLine(String sku, int quantity, BigDecimal unitPrice) {
}
