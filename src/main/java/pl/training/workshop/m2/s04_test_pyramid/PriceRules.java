package pl.training.workshop.m2.s04_test_pyramid;

import java.math.BigDecimal;
import java.util.List;

/**
 * Reguła ceny jako czyste obliczenie, bez wejścia i wyjścia. Implementacja pojawia się w kroku 2
 * ({@code PriceCalculator}) i od tego momentu ma szybkie testy jednostkowe. Nie zmieniaj.
 */
public interface PriceRules {
    /** Czy towar jest w cenniku. */
    boolean knows(String sku);

    /** Kwota do zapłaty: rabat 5% od 10 sztuk, dostawa 14.99 poniżej 200.00. Towary muszą być znane. */
    BigDecimal total(List<OrderLine> lines);
}
