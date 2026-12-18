package pl.training.workshop.m7.s13_return_asap;

import java.util.Optional;

/**
 * Kontrakt sceny: przez ten interfejs testy rozmawiają z każdym wariantem {@code CatalogSearch}.
 * Nie zmieniaj go - refaktoryzacja dzieje się wewnątrz wariantów.
 */
public interface SkuSearch {

    /** SKU pierwszej pozycji pasującej do zapytania albo pusty wynik. */
    Optional<String> firstSkuMatching(String query);

    /** Ile pozycji sprawdzono od utworzenia obiektu (statystyka dla działu katalogu). */
    int checked();
}
