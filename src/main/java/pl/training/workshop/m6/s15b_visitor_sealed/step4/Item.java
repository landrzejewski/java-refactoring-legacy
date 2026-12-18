package pl.training.workshop.m6.s15b_visitor_sealed.step4;

import java.math.BigDecimal;

/**
 * Krok 4: hierarchia zapieczętowana (Java 17). {@code permits} wymienia wszystkie klasy pozycji, więc
 * wyrażenie {@code switch} bez {@code default}, które je obejmuje, kompilator sprawdza pod kątem kompletności.
 * {@code sealed} bez modułów wymaga, żeby wszystkie klasy leżały w tym samym pakiecie.
 */
sealed interface Item permits Book, Food, GiftCard {
    BigDecimal net();
}
