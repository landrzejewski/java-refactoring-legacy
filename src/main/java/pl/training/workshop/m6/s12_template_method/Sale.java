package pl.training.workshop.m6.s12_template_method;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Sprzedaż jednego zamówienia w raporcie. Kwota z napisu, np. {@code new BigDecimal("19.99")}. */
public record Sale(LocalDate date, String orderId, BigDecimal amount) {
    /** Krótki opis do komunikatów asercji. */
    @Override
    public String toString() {
        return orderId + "@" + date;
    }
}
