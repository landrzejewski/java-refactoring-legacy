package pl.training.exercises.m6.ex04_product_query_builder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt ćwiczenia: zapytania katalogu wysyłane do wyszukiwarki produktów, zapisane jako parametry adresu.
 * Nie zmieniaj.
 */
public interface CatalogQueries {
    /** Szybkie wyszukiwanie z pola w nagłówku strony. */
    String quickSearch(String text);

    /** Strona kategorii: tylko dostępne produkty, od najtańszych. */
    String categoryPage(String category, int page);

    /** Filtr ceny w kategorii. */
    String priceRange(String category, BigDecimal minPrice, BigDecimal maxPrice);

    /** Kolejne zapytania dla rosnącego zestawu zaznaczonych marek: A, potem A i B, potem A, B i C. */
    List<String> brandFacets(String text, List<String> brands);
}
