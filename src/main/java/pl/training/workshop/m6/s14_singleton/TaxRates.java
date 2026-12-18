package pl.training.workshop.m6.s14_singleton;

import java.math.BigDecimal;

/**
 * Stawki VAT według kategorii produktu. Interfejs, przez który klasy otrzymują stawki w konstruktorze.
 * Kontrakt sceny - nie zmieniaj.
 */
public interface TaxRates {
    BigDecimal rateFor(String category);
}
