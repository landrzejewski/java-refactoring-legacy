package pl.training.exercises.m8.ex01a_tax_engine;

/**
 * Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj go.
 * Punkt wejścia to konstruktor {@code InvoiceService(Properties config)}.
 */
public interface Invoicing {
    InvoiceTotals totals(Invoice invoice);
}
