package pl.training.exercises.m8.ex03_birthday_points.solution;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import pl.training.exercises.m8.ex03_birthday_points.Customer;
import pl.training.exercises.m8.ex03_birthday_points.LoyaltyPoints;

/**
 * Rozwiązanie w trzech commitach:
 * (1) przygotowanie: data urodzenia trafia do reguły; (2) przygotowanie: data zakupu ze wstrzykniętego zegara;
 * (3) funkcja: podwójne punkty w miesiącu urodzin. Commity 1-2 przechodzą testy start bez zmian.
 */
public class LoyaltyProgram implements LoyaltyPoints {
    private final Clock clock;

    private LoyaltyProgram(Clock clock) {
        this.clock = clock;
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static LoyaltyProgram create(Clock clock) {
        return new LoyaltyProgram(clock);
    }

    @Override
    public int pointsFor(Customer customer, BigDecimal amount) {
        return PointsRule.points(amount, customer.regular(), customer.birthDate(), LocalDate.now(clock));
    }
}
