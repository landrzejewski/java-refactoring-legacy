package pl.training.workshop.m7.s06_parameter_object;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Wpis księgi sprzedaży: sklep, dzień, rodzaj, kwota i waluta. Wspólny dla wariantów - nie zmieniaj. */
public record Sale(String shopId, LocalDate day, SaleKind kind, BigDecimal amount, String currency) {
}
