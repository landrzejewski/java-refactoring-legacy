package pl.training.workshop.m8.s05_quality_gate;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: opłaty za dostawę według stref. Nie zmieniaj. Punkt wejścia wariantu:
 * konstruktor {@code new DeliveryZones()}.
 */
public interface DeliveryFees {
    BigDecimal feeFor(String country);

    /** Etykieta dla koszyka, np. {@code "Z1: 14,99 zł"} (polski format liczby). */
    String label(String country);

    /** Obsługiwane kraje. Wywołujący dopisuje do zwróconej listy kraje z promocji, więc lista jest modyfikowalna. */
    List<String> supportedCountries();
}
