package pl.training.workshop.m7.s13_return_asap;

import java.util.Locale;

/**
 * Pozycja katalogu. {@code sku} bywa {@code null}: pozycja robocza, której dział katalogu nie nadał jeszcze
 * numeru. Taka pozycja może pasować do zapytania - i wtedy wyszukiwanie kończy się bez wyniku (slajd 7.13).
 * Kontrakt sceny, nie zmieniaj.
 */
public record CatalogItem(String sku, String name) {

    /** Dopasowanie bez rozróżniania wielkości liter. Zapytanie {@code null} kończy się wyjątkiem NPE. */
    public boolean matches(String query) {
        return name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }
}
