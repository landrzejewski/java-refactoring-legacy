package pl.training.exercises.m8.ex03_birthday_points.start;

import java.math.BigDecimal;
import java.time.Clock;

import pl.training.exercises.m8.ex03_birthday_points.Customer;
import pl.training.exercises.m8.ex03_birthday_points.LoyaltyPoints;

/**
 * Start. Nowe wymaganie: podwójne punkty w miesiącu urodzin klienta. Reguła dostaje dziś tylko kwotę
 * i informację „stały klient” - nie zna ani daty urodzenia, ani daty zakupu.
 */
public class LoyaltyProgram implements LoyaltyPoints {

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. Zegar jest jeszcze nieużywany. */
    public static LoyaltyProgram create(Clock clock) {
        return new LoyaltyProgram();
    }

    @Override
    public int pointsFor(Customer customer, BigDecimal amount) {
        return PointsRule.points(amount, customer.regular());
    }
}
