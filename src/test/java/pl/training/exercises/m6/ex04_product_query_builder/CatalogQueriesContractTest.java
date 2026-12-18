package pl.training.exercises.m6.ex04_product_query_builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Zapytania katalogu zapisane przed refaktoryzacją. Wspólne dla start (Twój kod) i solution. */
abstract class CatalogQueriesContractTest {

    protected abstract CatalogQueries newCatalog();

    /** Łapie budowniczego, którego pola {@code int} startują od 0, a {@code sort} od {@code null}. */
    @Test
    @DisplayName("szybkie wyszukiwanie: strona 0, 20 wyników, sortowanie po trafności")
    void quickSearchUsesDefaults() {
        assertEquals("text=kubek&page=0&size=20&sort=relevance", newCatalog().quickSearch("kubek"));
    }

    @Test
    @DisplayName("strona kategorii: tylko dostępne, 48 wyników, od najtańszych")
    void categoryPage() {
        assertEquals("category=kuchnia&inStock=true&page=2&size=48&sort=price_asc",
                newCatalog().categoryPage("kuchnia", 2));
    }

    @Test
    @DisplayName("filtr ceny: obie granice w zapytaniu, równe granice są dozwolone")
    void priceRange() {
        assertEquals("category=kuchnia&minPrice=20.00&maxPrice=50.00&page=0&size=20&sort=price_asc",
                newCatalog().priceRange("kuchnia", new BigDecimal("20.00"), new BigDecimal("50.00")));
        assertEquals("category=kuchnia&minPrice=20.00&maxPrice=20.00&page=0&size=20&sort=price_asc",
                newCatalog().priceRange("kuchnia", new BigDecimal("20.00"), new BigDecimal("20.00")));
    }

    /**
     * Reguła obejmuje dwa pola, więc sprawdza się ją, gdy znane są oba. Łapie sprawdzanie w metodzie
     * {@code minPrice(...)}, która nie zna jeszcze górnej granicy, i własny komunikat budowniczego.
     */
    @Test
    @DisplayName("odwrócone granice ceny: IllegalArgumentException z tym samym komunikatem")
    void invertedPriceRangeIsRejected() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> newCatalog().priceRange("kuchnia", new BigDecimal("50.00"), new BigDecimal("20.00")));
        assertEquals("minPrice > maxPrice", error.getMessage());
    }

    /**
     * Łapie budowniczego, który przekazuje zapytaniu własną listę marek zamiast kopii. Kolejne wywołania
     * budowniczego zmieniałyby wtedy zapytania zbudowane wcześniej (slajd „Moment sprawdzania danych…”).
     */
    @Test
    @DisplayName("filtry marek: każde zapytanie ma marki zaznaczone do swojej chwili")
    void brandFacetsDoNotShareBrands() {
        assertEquals(List.of(
                "text=kubek&brand=Ceramix&page=0&size=20&sort=relevance",
                "text=kubek&brand=Ceramix,Porcelana&page=0&size=20&sort=relevance",
                "text=kubek&brand=Ceramix,Porcelana,Glinka&page=0&size=20&sort=relevance"),
                newCatalog().brandFacets("kubek", List.of("Ceramix", "Porcelana", "Glinka")));
    }
}
