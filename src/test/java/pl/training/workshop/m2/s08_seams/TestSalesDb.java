package pl.training.workshop.m2.s08_seams;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dane sprzedaży w pamięci dla testów: liczy „otwarcia bazy” i zapamiętuje dni, o które pytano.
 * Sprzedaż istnieje tylko dla 2026-03-02 - raport z innym dniem będzie pusty.
 */
final class TestSalesDb {
    static final LocalDate REPORT_DAY = LocalDate.of(2026, 3, 2);

    int openings;
    final List<LocalDate> askedDays = new ArrayList<>();

    /** Odpowiednik {@code new SalesDatabase()}: każde wywołanie to nowe połączenie. */
    TestSalesDb open() {
        openings++;
        return this;
    }

    List<Sale> salesOf(LocalDate day) {
        askedDays.add(day);
        return day.equals(REPORT_DAY)
                ? List.of(new Sale("A-100", new BigDecimal("450.00")), new Sale("C-300", new BigDecimal("29.97")))
                : List.of();
    }
}
