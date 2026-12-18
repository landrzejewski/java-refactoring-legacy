package pl.training.workshop.m7.s05_break_method;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie raportu sprzedaży przed podziałem metody: dokładny tekst, odsiewanie złych wpisów,
 * kolejność z remisami i to, czego raport NIE robi (nie zmienia listy wywołującego).
 * Wspólne dla start i wszystkich kroków.
 */
abstract class SalesReportContractTest {
    private static final SaleEntry BOOK_0930 = entry("BOOK-1", "09:30", 1, "89.00");
    private static final SaleEntry CABLE_0915 = entry("CABLE-1", "09:15", 3, "59.70");
    private static final SaleEntry MUG_0930 = entry("MUG-1", "09:30", 2, "49.00");

    protected abstract SalesReport report();

    private static SaleEntry entry(String sku, String time, int quantity, String amount) {
        return new SaleEntry(sku, LocalDateTime.parse("2026-03-14T" + time), quantity, new BigDecimal(amount));
    }

    @Test
    @DisplayName("dokładny tekst: nagłówek, wiersze po czasie, podsumowanie")
    void exactText() {
        String text = report().build(new ArrayList<>(List.of(MUG_0930, BOOK_0930, CABLE_0915)));
        assertEquals("""
                RAPORT SPRZEDAZY
                09:15 CABLE-1 x3 59.70
                09:30 BOOK-1 x1 89.00
                09:30 MUG-1 x2 49.00
                RAZEM: 3 poz., 197.70 zl
                """, text);
    }

    /** Łapie sortowanie w miejscu listy otrzymanej od klienta zamiast kopii (slajd 7.5). */
    @Test
    @DisplayName("lista wywołującego jest po build taka sama jak przed")
    void callerListIsNotModified() {
        List<SaleEntry> entries = new ArrayList<>(List.of(MUG_0930, BOOK_0930, CABLE_0915));
        report().build(entries);
        assertEquals(List.of(MUG_0930, BOOK_0930, CABLE_0915), entries);
    }

    /** Łapie sortowanie listy klienta w miejscu: lista niemodyfikowalna rzuciłaby UnsupportedOperationException. */
    @Test
    @DisplayName("niemodyfikowalna lista wejściowa jest w porządku")
    void acceptsUnmodifiableInput() {
        String text = report().build(List.of(BOOK_0930, CABLE_0915));
        assertEquals("09:15 CABLE-1 x3 59.70", text.lines().toList().get(1));
    }

    /** Łapie „uproszczenie” pętli kopiującej do {@code List.copyOf}, które rzuca NPE na elemencie null. */
    @Test
    @DisplayName("wpis null jest pomijany, a nie kończy się NullPointerException")
    void nullEntryIsSkipped() {
        String text = report().build(Arrays.asList(BOOK_0930, null, CABLE_0915));
        assertEquals("RAZEM: 2 poz., 148.70 zl", text.lines().toList().getLast());
    }

    @Test
    @DisplayName("wpisy bez SKU i z zerową liczbą sztuk są pomijane")
    void invalidEntriesAreSkipped() {
        String text = report().build(List.of(entry(" ", "08:00", 1, "1.00"), entry("PEN-1", "08:05", 0, "2.00"),
                BOOK_0930));
        assertEquals("""
                RAPORT SPRZEDAZY
                09:30 BOOK-1 x1 89.00
                RAZEM: 1 poz., 89.00 zl
                """, text);
    }

    @Test
    @DisplayName("ta sama godzina: kolejność po SKU, a przy tym samym SKU kolejność wejścia (sortowanie stabilne)")
    void tiesAreOrderedBySkuThenInputOrder() {
        SaleEntry mugTwice = entry("MUG-1", "09:30", 5, "122.50");
        String text = report().build(List.of(MUG_0930, mugTwice, BOOK_0930));
        assertEquals(List.of("09:30 BOOK-1 x1 89.00", "09:30 MUG-1 x2 49.00", "09:30 MUG-1 x5 122.50"),
                text.lines().toList().subList(1, 4));
    }

    @Test
    @DisplayName("puste wejście daje sam nagłówek")
    void emptyInputGivesHeaderOnly() {
        assertEquals("RAPORT SPRZEDAZY\n", report().build(List.of()));
    }
}
