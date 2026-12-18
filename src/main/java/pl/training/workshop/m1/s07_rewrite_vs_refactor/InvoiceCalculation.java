package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import java.util.List;

/**
 * Granica wyliczania faktury (strategia pośrednia „opakowanie interfejsem”, slajd 1.7). Za nią może stać stary
 * kalkulator albo nowa implementacja - i obie da się porównać tymi samymi testami. Nie zmieniaj go.
 */
public interface InvoiceCalculation {
    InvoiceTotals calculate(List<InvoiceLine> lines, String buyerVatId);
}
