package pl.training.workshop.m1.s01_legacy_definition;

import java.util.List;

/** Kontrakt sceny: wyliczenie sum zamówienia. Nie zmieniaj go - testy rozmawiają przez niego z każdym wariantem. */
public interface TotalsCalculation {
    Totals calculate(List<CartLine> lines, int paidOrders);
}
