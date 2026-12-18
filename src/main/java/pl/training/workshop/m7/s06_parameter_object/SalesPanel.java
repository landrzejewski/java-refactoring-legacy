package pl.training.workshop.m7.s06_parameter_object;

import java.time.LocalDate;

/**
 * Kontrakt sceny: panel sprzedaży, przez który testy rozmawiają z każdym wariantem. Daty i waluta przychodzą
 * z formularza, więc na tej granicy zlepek zostaje. Implementuje go {@code SalesDashboard}. Nie zmieniaj.
 */
public interface SalesPanel {
    /** Pełne podsumowanie: przychód, zwroty i średnia dzienna. */
    String summary(String shopId, LocalDate from, LocalDate to, String currency);

    /** Kafelek „średnio dziennie” - liczy tylko średnią. */
    String dailyAverage(String shopId, LocalDate from, LocalDate to, String currency);
}
