package pl.training.exercises.m8.ex01_rates.supplier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Nowy dostawca kursów (biblioteka zewnętrzna, której nie zmieniamy). Zwraca dane w postaci obiektów,
 * a kurs zawsze dotyczy jednej jednostki waluty.
 */
public final class RatesApiClient {

    public record Rate(String currency, BigDecimal plnPerUnit) {
    }

    public record RatesResponse(LocalDate effectiveDate, List<Rate> rates) {
    }

    public RatesResponse latest() {
        return new RatesResponse(LocalDate.of(2026, 3, 2), List.of(
                new Rate("CHF", new BigDecimal("4.5612")),
                new Rate("EUR", new BigDecimal("4.2950")),
                new Rate("GBP", new BigDecimal("5.0123")),
                new Rate("HUF", new BigDecimal("0.010915")),
                new Rate("JPY", new BigDecimal("0.026750")),
                new Rate("USD", new BigDecimal("3.9870"))));
    }
}
