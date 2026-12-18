package pl.training.exercises.m4.ex10_shipping_fees;

/** Kontrakt ćwiczenia: opłata za dostawę zamówienia. Nie zmieniaj. */
public interface FeeCalculator {
    FeeQuote fee(int itemCount, java.math.BigDecimal weightKg);
}
