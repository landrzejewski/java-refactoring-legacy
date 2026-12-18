package pl.training.workshop.m6.s13_one_many;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie wyszukiwania zapisane PRZED wprowadzeniem Kompozytu (krok 1 „Przebiegu refaktoryzacji do wzorca”).
 * Każdy wariant (start, step1...) musi dać te same produkty w tej samej kolejności.
 *
 * <p>Najważniejsze przypadki to te, o których mówi slajd „Pusta grupa i skutki naliczane raz na operację”:
 * pusta lista specyfikacji i kolejność wyników.
 */
abstract class ProductSearchContractTest {
    // kolejność w katalogu celowo NIE jest alfabetyczna ani według ceny
    static final Product PHONE = new Product("PHONE-1", "Telefon", "black", new BigDecimal("1299.99"), true);
    static final Product MUG = new Product("MUG-1", "Kubek", "red", new BigDecimal("24.50"), true);
    static final Product CABLE = new Product("CABLE-1", "Kabel USB", "black", new BigDecimal("19.90"), true);
    static final Product BOOK = new Product("BOOK-1", "Refaktoryzacja", "red", new BigDecimal("89.00"), false);
    static final Product CASE = new Product("CASE-1", "Etui", "Black", new BigDecimal("50.00"), false);
    static final List<Product> CATALOG = List.of(PHONE, MUG, CABLE, BOOK, CASE);

    /** Hook wariantu: punkt wejścia danego kroku. */
    protected abstract ProductSearch newSearch(List<Product> products);

    /**
     * Hook wariantu: kompozyt „wszystkie z” albo {@code null}, gdy wariant go jeszcze nie ma (start).
     * Testy kompozytu są wtedy pomijane, a nie czerwone.
     */
    protected Spec allOf(List<Spec> specs) {
        return null;
    }

    private ProductSearch search() {
        return newSearch(CATALOG);
    }

    private static SearchCriteria criteria(String color, String maxPrice, boolean onlyAvailable) {
        return new SearchCriteria(color, maxPrice == null ? null : new BigDecimal(maxPrice), onlyAvailable);
    }

    @Nested
    @DisplayName("wyszukiwarka (kilka kryteriów)")
    class Search {
        /**
         * Łapie: kompozyt „którekolwiek z” (anyMatch) albo „optymalizację” {@code if (specs.isEmpty()) return List.of()}.
         * {@code allMatch} na pustej liście daje {@code true}, więc pusty formularz pokazuje cały katalog.
         */
        @Test
        @DisplayName("pusty formularz (pusta lista specyfikacji) zwraca wszystkie produkty")
        void emptyCriteriaReturnWholeCatalog() {
            assertEquals(CATALOG, search().search(SearchCriteria.none()));
        }

        @Test
        @DisplayName("kilka kryteriów łączy się przez „i”")
        void criteriaAreCombinedWithAnd() {
            assertEquals(List.of(CABLE), search().search(criteria("black", "100.00", true)));
        }

        /** Łapie: sortowanie wyników albo zbieranie ich do zbioru przy przepisywaniu filtrowania. */
        @Test
        @DisplayName("wyniki są w kolejności katalogu, a nie według nazwy czy ceny")
        void resultsKeepCatalogOrder() {
            assertEquals(List.of(PHONE, CABLE, CASE), search().search(criteria("black", null, false)));
        }

        @Test
        @DisplayName("cena równa limitowi nie spełnia kryterium „poniżej” (granica)")
        void priceEqualToLimitIsExcluded() {
            assertEquals(List.of(MUG, CABLE), search().search(criteria(null, "50.00", false)));
        }

        @Test
        @DisplayName("kolor porównywany bez względu na wielkość liter")
        void colorIgnoresCase() {
            assertEquals(List.of(PHONE, CABLE, CASE), search().search(criteria("BLACK", null, false)));
        }

        @Test
        @DisplayName("nieznany kolor daje pustą listę, a nie błąd")
        void unknownColorGivesEmptyResult() {
            assertEquals(List.of(), search().search(criteria("green", null, false)));
        }
    }

    @Nested
    @DisplayName("moduł promocji (jedna specyfikacja)")
    class Promotion {
        @Test
        @DisplayName("jedna specyfikacja filtruje katalog")
        void singleSpecFilters() {
            assertEquals(List.of(PHONE, MUG, CABLE), search().promotion(new InStock()));
        }

        @Test
        @DisplayName("specyfikacja zdefiniowana przez marketing jako lambda też działa")
        void lambdaSpecWorks() {
            assertEquals(List.of(BOOK), search().promotion(product -> product.sku().startsWith("BOOK")));
        }
    }

    @Nested
    @DisplayName("kompozyt AllOf (od kroku 1)")
    class Composite {
        @Test
        @DisplayName("pusty AllOf przepuszcza każdy produkt")
        void emptyAllOfAcceptsEverything() {
            Spec empty = allOf(List.of());
            assumeTrue(empty != null, "wariant nie ma jeszcze kompozytu");
            assertEquals(CATALOG, search().promotion(empty));
        }

        @Test
        @DisplayName("AllOf można zagnieździć: grupa w grupie działa jak jedna specyfikacja")
        void nestedAllOfWorksLikeSingleSpec() {
            Spec cheapAndAvailable = allOf(List.of(new PriceBelow(new BigDecimal("100.00")), new InStock()));
            assumeTrue(cheapAndAvailable != null, "wariant nie ma jeszcze kompozytu");
            Spec blackCheapAvailable = allOf(List.of(new ColorIs("black"), cheapAndAvailable));
            assertEquals(List.of(CABLE), search().promotion(blackCheapAvailable));
        }
    }
}
