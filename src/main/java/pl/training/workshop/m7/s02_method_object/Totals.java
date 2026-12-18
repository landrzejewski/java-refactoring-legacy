package pl.training.workshop.m7.s02_method_object;

import java.math.BigDecimal;

/**
 * Wynik wyceny zamówienia: wartość towaru po promocjach, opłaty, rabat z kuponu, VAT, kwota do zapłaty
 * i liczba linii objętych promocją wielosztukową. Nie zmieniaj.
 */
public record Totals(BigDecimal net, BigDecimal handlingFee, BigDecimal discount, BigDecimal tax, BigDecimal gross,
                     int discountedLines) {
}
