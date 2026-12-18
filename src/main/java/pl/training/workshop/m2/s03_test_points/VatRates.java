package pl.training.workshop.m2.s03_test_points;

import java.math.BigDecimal;

/** Stawki VAT według kategorii towaru, np. 0.23. Nie zmieniaj. */
public interface VatRates {
    BigDecimal rateFor(String category);
}
