package pl.training.workshop.m7.s13_return_asap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie wyszukiwania SKU zapisane przed refaktoryzacją (slajdy 7.13). Każdy wariant musi dać
 * ten sam wynik, ten sam licznik {@code checked} i ten sam dziennik - także na ścieżkach, które
 * naiwny „natychmiastowy zwrot” psuje.
 */
abstract class CatalogSearchContractTest {
    private static final List<CatalogItem> CATALOG = List.of(
            new CatalogItem("BOOK-1", "Refaktoryzacja"),
            new CatalogItem("CABLE-1", "Kabel USB-C"),
            new CatalogItem("PHONE-1", "Telefon"),
            new CatalogItem(null, "Etui na telefon (robocze)"),
            new CatalogItem("CASE-2", "Etui na telefon"),
            new CatalogItem("MUG-1", "Kubek"));

    private final List<String> searchLog = new ArrayList<>();

    /** Hook wariantu: jak utworzyć wyszukiwarkę w danym kroku. */
    protected abstract SkuSearch newSearch(List<CatalogItem> items, List<String> searchLog);

    private SkuSearch search() {
        return newSearch(CATALOG, searchLog);
    }

    @Nested
    @DisplayName("wynik")
    class Result {
        @Test
        @DisplayName("pasująca pozycja zwraca swoje SKU")
        void matchReturnsSku() {
            assertEquals(Optional.of("CABLE-1"), search().firstSkuMatching("kabel"));
        }

        @Test
        @DisplayName("brak dopasowania zwraca pusty wynik")
        void noMatchReturnsEmpty() {
            assertEquals(Optional.empty(), search().firstSkuMatching("laptop"));
        }

        @Test
        @DisplayName("przy kilku pasujących wygrywa pierwsza (PHONE-1, nie etui)")
        void firstMatchWins() {
            assertEquals(Optional.of("PHONE-1"), search().firstSkuMatching("telefon"));
        }

        /**
         * Łapie dwa naiwne ruchy: warunek pętli {@code result == null} zamiast flagi (szuka dalej i zwraca
         * CASE-2) oraz {@code stream().map(CatalogItem::sku).findFirst()} (NPE dla wartości {@code null}).
         */
        @Test
        @DisplayName("trafienie bez SKU kończy wyszukiwanie pustym wynikiem, bez NPE i bez szukania dalej")
        void matchWithoutSkuStopsWithEmptyResult() {
            SkuSearch search = search();
            assertEquals(Optional.empty(), search.firstSkuMatching("etui"));
            assertEquals(4, search.checked());
        }
    }

    @Nested
    @DisplayName("licznik sprawdzonych pozycji")
    class Counter {
        @Test
        @DisplayName("brak dopasowania sprawdza wszystkie pozycje")
        void noMatchChecksAllItems() {
            SkuSearch search = search();
            search.firstSkuMatching("laptop");
            assertEquals(CATALOG.size(), search.checked());
        }

        /** Łapie {@code return} postawiony PRZED {@code checked++}: trafienie nie zostałoby policzone (2 zamiast 3). */
        @Test
        @DisplayName("trafienie na indeksie 2 liczy 3 sprawdzone pozycje - także samo trafienie")
        void matchAtIndexTwoCountsThree() {
            SkuSearch search = search();
            search.firstSkuMatching("telefon");
            assertEquals(3, search.checked());
        }

        @Test
        @DisplayName("licznik sumuje się między wywołaniami")
        void counterAccumulates() {
            SkuSearch search = search();
            search.firstSkuMatching("refaktoryzacja");
            search.firstSkuMatching("kubek");
            assertEquals(1 + 6, search.checked());
        }
    }

    @Nested
    @DisplayName("dziennik wyszukiwań")
    class Log {
        /** Łapie wczesny {@code return} w tej samej metodzie, w której stoi {@code searchLog.add}. */
        @Test
        @DisplayName("zapytanie trafia do dziennika na każdej ścieżce: trafienie, brak, trafienie bez SKU")
        void everyPathIsLogged() {
            SkuSearch search = search();
            search.firstSkuMatching("kabel");
            search.firstSkuMatching("laptop");
            search.firstSkuMatching("etui");
            assertEquals(List.of("kabel", "laptop", "etui"), searchLog);
        }

        /**
         * Łapie przeniesienie dziennika do {@code finally}: blok wykonałby się także po wyjątku, czego start
         * nie robił. Jeśli zespół chce logować także nieudane wyszukiwania, to osobna, świadoma zmiana.
         */
        @Test
        @DisplayName("wyjątek podczas wyszukiwania nie zapisuje dziennika - tak jak w start")
        void failedSearchIsNotLogged() {
            SkuSearch search = search();
            assertThrows(NullPointerException.class, () -> search.firstSkuMatching(null));
            assertEquals(List.of(), searchLog);
        }

        @Test
        @DisplayName("pusty katalog: pusty wynik, zero sprawdzonych, zapytanie zapisane")
        void emptyCatalog() {
            SkuSearch search = newSearch(List.of(), searchLog);
            assertEquals(Optional.empty(), search.firstSkuMatching("kabel"));
            assertEquals(0, search.checked());
            assertEquals(List.of("kabel"), searchLog);
        }
    }
}
