package pl.training.exercises.m8.ex03_birthday_points;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: punkty za zakup. Nie zmieniaj. Punkt wejścia: {@code LoyaltyProgram.create(Clock clock)}.
 */
public interface LoyaltyPoints {
    int pointsFor(Customer customer, BigDecimal amount);
}
