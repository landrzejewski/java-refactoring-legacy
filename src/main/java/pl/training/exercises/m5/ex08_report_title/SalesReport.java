package pl.training.exercises.m5.ex08_report_title;

/**
 * Kontrakt ćwiczenia: raport sprzedaży. Implementują go {@code DailySalesReport} i {@code MonthlySalesReport}
 * (konstruktory {@code DailySalesReport(LocalDate, BigDecimal)} i {@code MonthlySalesReport(YearMonth, String,
 * BigDecimal)} - nie zmieniaj sygnatur). Nie zmieniaj go.
 */
public interface SalesReport {
    String title();

    /** Tytuł w pierwszym wierszu, potem szczegóły. */
    String render();
}
