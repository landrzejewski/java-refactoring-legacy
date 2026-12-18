package pl.training.workshop.m7.s02_method_object;

/** Kontrakt sceny: przez ten interfejs testy rozmawiają z każdym wariantem {@code OrderTotalsService}. Nie zmieniaj. */
public interface TotalsCalculator {
    Totals totals(Order order);
}
