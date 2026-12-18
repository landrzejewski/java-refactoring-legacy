package pl.training.workshop.m3.s12_cleanarchitecture.step3.app;

import java.math.BigDecimal;

/**
 * Wynik przypadku użycia: identyfikator rezerwacji i kwota do zapłaty. Kontroler tłumaczy go na
 * odpowiedź "201 ...".
 * <p>Powstał w kroku 1. Do końca sceny zmienia się tylko jego pakiet.
 */
public record Booking(String id, BigDecimal total) {
}
