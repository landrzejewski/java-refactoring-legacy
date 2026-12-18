package pl.training.workshop.m2.s05_test_doubles;

import java.math.BigDecimal;

/** Stawki podatku według kraju dostawy, np. 0.23 dla PL. Nie zmieniaj. */
@FunctionalInterface
public interface TaxRates {
    BigDecimal rateFor(String country);
}
