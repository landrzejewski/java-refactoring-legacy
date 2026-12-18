package pl.training.exercises.m2.ex02_loyalty_weekend;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Kontrakt ćwiczenia: punkty lojalnościowe za opłacone zamówienie. Nie zmieniaj. */
public interface Loyalty {
    int pointsFor(BigDecimal amount, LocalDate orderDate, boolean regularCustomer);
}
