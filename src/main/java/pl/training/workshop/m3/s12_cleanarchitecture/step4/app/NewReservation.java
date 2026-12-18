package pl.training.workshop.m3.s12_cleanarchitecture.step4.app;

import java.math.BigDecimal;

/**
 * Dane, które przypadek użycia przekazuje portowi zapisu: rekord z nazwanymi polami, a nie
 * {@code Object[]}. O kolejności kolumn w tabeli wie tylko adapter.
 * <p>Powstał w kroku 2. Do końca sceny zmienia się tylko jego pakiet.
 */
public record NewReservation(String email, String format, int seats, BigDecimal total) {
}
