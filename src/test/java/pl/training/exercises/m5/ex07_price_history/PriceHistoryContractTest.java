package pl.training.exercises.m5.ex07_price_history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Historia cen przed i po zastąpieniu dziedziczenia po {@code TreeMap} kompozycją. Wspólne dla start (Twój kod)
 * i solution. Grupa „import cennika” to testy charakteryzujące: przypinają to, co start robi dziś na JDK 26
 * (sprawdzone), także tam, gdzie wynik wydaje się dziwny.
 */
abstract class PriceHistoryContractTest {
    private static final LocalDate JAN = LocalDate.of(2026, 1, 1);
    private static final LocalDate FEB = LocalDate.of(2026, 2, 1);
    private static final LocalDate MAR = LocalDate.of(2026, 3, 1);

    private final EventLog log = new EventLog();
    private final PriceAudit audit = (sku, date, oldPrice, newPrice) ->
            log.record("audit " + sku + " " + date + ": " + oldPrice + " -> " + newPrice);

    /** Hook wariantu: {@code new PriceHistory(sku, audit)}. */
    protected abstract PriceHistoryView newHistory(String sku, PriceAudit audit);

    private PriceHistoryView history() {
        return newHistory("SKU-7", audit);
    }

    private static TreeMap<LocalDate, BigDecimal> supplierFeed() {
        TreeMap<LocalDate, BigDecimal> feed = new TreeMap<>();
        feed.put(FEB, new BigDecimal("89.00"));
        feed.put(JAN, new BigDecimal("99.00"));
        return feed;
    }

    @Nested
    @DisplayName("zmiana ceny")
    class SinglePrice {
        @Test
        @DisplayName("put zapisuje zmianę w audycie z poprzednią ceną")
        void putIsAudited() {
            PriceHistoryView history = history();
            assertNull(history.put(JAN, new BigDecimal("99.00")));
            assertEquals(new BigDecimal("99.00"), history.put(JAN, new BigDecimal("95.00")));
            assertEquals(List.of("audit SKU-7 2026-01-01: null -> 99.00", "audit SKU-7 2026-01-01: 99.00 -> 95.00"),
                    log.events());
        }

        @Test
        @DisplayName("cena w dniu to ostatnia ustalona nie później niż tego dnia")
        void priceOnUsesFloorDate() {
            PriceHistoryView history = history();
            history.put(JAN, new BigDecimal("99.00"));
            history.put(MAR, new BigDecimal("79.00"));
            assertEquals(new BigDecimal("99.00"), history.priceOn(LocalDate.of(2026, 2, 28)));
            assertEquals(new BigDecimal("79.00"), history.priceOn(MAR));
        }

        @Test
        @DisplayName("przed pierwszą ceną: wyjątek z SKU i datą")
        void noPriceBeforeFirstDate() {
            PriceHistoryView history = history();
            history.put(FEB, new BigDecimal("89.00"));
            var error = assertThrows(IllegalArgumentException.class, () -> history.priceOn(JAN));
            assertEquals("no price for SKU-7 on 2026-01-01", error.getMessage());
        }
    }

    @Nested
    @DisplayName("import cennika (charakterystyka)")
    class Import {
        /**
         * Przypięte zachowanie start: {@code TreeMap.putAll} posortowanej mapy do pustej mapy buduje drzewo bez
         * {@code put}, więc audyt nic nie dostaje. Łapie naiwną kompozycję z {@code putAll} jako pętlą po
         * {@code put} - „oczywiście poprawną”, ale zmieniającą wynik.
         */
        @Test
        @DisplayName("pierwszy import posortowanego cennika nie trafia do audytu")
        void firstSortedImportIsNotAudited() {
            PriceHistoryView history = history();
            history.putAll(supplierFeed());
            assertEquals(2, history.size());
            assertEquals(new BigDecimal("89.00"), history.priceOn(FEB));
            assertEquals(List.of(), log.events());
        }

        /** Łapie kompozycję, w której {@code putAll} zawsze deleguje do pola i pomija audyt. */
        @Test
        @DisplayName("import do niepustej historii: każda pozycja w audycie, w kolejności dat")
        void importIntoExistingHistoryIsAudited() {
            PriceHistoryView history = history();
            history.put(MAR, new BigDecimal("79.00"));
            log.clear();
            history.putAll(supplierFeed());
            assertEquals(List.of("audit SKU-7 2026-01-01: null -> 99.00", "audit SKU-7 2026-02-01: null -> 89.00"),
                    log.events());
        }

        @Test
        @DisplayName("import nieposortowanej mapy do pustej historii: każda pozycja w audycie")
        void unsortedImportIsAudited() {
            Map<LocalDate, BigDecimal> feed = new LinkedHashMap<>();
            feed.put(FEB, new BigDecimal("89.00"));
            feed.put(JAN, new BigDecimal("99.00"));
            PriceHistoryView history = history();
            history.putAll(feed);
            assertEquals(List.of("audit SKU-7 2026-02-01: null -> 89.00", "audit SKU-7 2026-01-01: null -> 99.00"),
                    log.events());
        }
    }
}
