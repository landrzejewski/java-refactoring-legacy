package pl.training.exercises.m6.ex06_shipping_quote_decorator;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: wycena przesyłki kurierskiej. Nie zmieniaj. */
public interface Quotes {
    BigDecimal price(QuoteRequest request);

    /** Opis usług w podsumowaniu zamówienia, np. {@code Kurier + pobranie + sobota}. */
    String summary(QuoteRequest request);

    /** Nadruk na etykiecie: {@code KURIER | POBRANIE} albo {@code KURIER | OPŁACONA}. */
    String label(QuoteRequest request);
}
