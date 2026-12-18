package pl.training.workshop.m2.s02_two_hats;

import java.math.BigDecimal;

/** Kontrakt sceny: przez ten interfejs testy rozmawiają z każdym wariantem kalkulatora. Nie zmieniaj. */
public interface Shipping {
    /** Koszt dostawy dla kodu przewoźnika, wartości zamówienia i wagi paczki w kilogramach. */
    BigDecimal cost(String carrier, BigDecimal orderValue, double weightKg);

    /** Link do śledzenia paczki. Klasę formatującą link wskazuje konfiguracja {@link CarrierConfiguration}. */
    String trackingUrl(String carrier, String parcelNumber);
}
