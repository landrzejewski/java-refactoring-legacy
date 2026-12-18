package pl.training.exercises.m5.ex08_report_title;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Raporty sprzedaży wołane przez typ bazowy. Wspólne dla start (Twój kod) i solution. */
abstract class ReportTitleContractTest {
    protected abstract SalesReport newDailyReport(LocalDate day, BigDecimal revenue);

    protected abstract SalesReport newMonthlyReport(YearMonth month, String region, BigDecimal revenue);

    /**
     * Czy tytuł raportu miesięcznego zawiera region. To nowa reguła biznesowa, a nie refaktoryzacja: wprowadza
     * ją dopiero rozwiązanie (osobny commit i osobny test), więc {@code SolutionTest} nadpisuje hook.
     */
    protected boolean monthlyTitleShowsRegion() {
        return false;
    }

    private SalesReport daily() {
        return newDailyReport(LocalDate.of(2026, 12, 18), new BigDecimal("15230.50"));
    }

    private SalesReport monthly() {
        return newMonthlyReport(YearMonth.of(2026, 11), "Mazowsze", new BigDecimal("412000.00"));
    }

    @Test
    @DisplayName("tytuł raportu dziennego")
    void dailyTitle() {
        assertEquals("Sprzedaż dzienna 2026-12-18", daily().title());
    }

    @Test
    @DisplayName("tytuł raportu miesięcznego (z regionem dopiero po nowej regule)")
    void monthlyTitle() {
        String expected = monthlyTitleShowsRegion()
                ? "Sprzedaż miesięczna 2026-11 – Mazowsze"
                : "Sprzedaż miesięczna 2026-11";
        assertEquals(expected, monthly().title());
    }

    /**
     * Łapie dodanie regionu do {@code buildTitle()}, które wciąż jest wołane z konstruktora {@code Report}:
     * pole {@code region} podklasy ma wtedy wartość null.
     */
    @Test
    @DisplayName("żaden tytuł nie zawiera null")
    void noTitleContainsNull() {
        for (SalesReport report : List.of(daily(), monthly())) {
            assertFalse(report.title().contains("null"), report.title());
        }
    }

    @Test
    @DisplayName("render: tytuł w pierwszym wierszu, potem szczegóły")
    void renderStartsWithTitle() {
        assertEquals("Sprzedaż dzienna 2026-12-18\nPrzychód: 15230.50 zł", daily().render());
        assertEquals(monthly().title() + "\nRegion: Mazowsze\nPrzychód: 412000.00 zł", monthly().render());
    }
}
