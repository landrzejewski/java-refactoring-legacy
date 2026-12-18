package pl.training.exercises.m8.ex03_birthday_points;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Commit 3 (funkcja): testy nowej reguły. Kontrakt start nadal obowiązuje. */
@DisplayName("m8/ex03 solution")
final class SolutionTest extends BirthdayPointsContractTest {
    private static final Customer DECEMBER = new Customer("C4", LocalDate.of(1992, 12, 24), false);

    @Override
    protected LoyaltyPoints program(Clock clock) {
        return pl.training.exercises.m8.ex03_birthday_points.solution.LoyaltyProgram.create(clock);
    }

    @Test
    @DisplayName("miesiąc urodzin: podwójne punkty, liczone od pełnych dziesiątek (15 zł to 2)")
    void birthdayMonthDoublesPoints() {
        assertEquals(20, points("2026-12-18T10:00", DECEMBER, "100.00"));
        assertEquals(2, points("2026-12-18T10:00", DECEMBER, "15.00"));
    }

    @Test
    @DisplayName("granica miesiąca w czasie polskim: 1.12 00:30 tak, 30.11 23:30 nie")
    void monthBoundaryInLocalTime() {
        assertEquals(20, points("2026-12-01T00:30", DECEMBER, "100.00"));
        assertEquals(10, points("2026-11-30T23:30", DECEMBER, "100.00"));
    }

    @Test
    @DisplayName("premie się nie sumują: stały klient w miesiącu urodzin ma x2, nie x4")
    void bonusesDoNotStack() {
        assertEquals(20, points("2026-12-18T10:00", new Customer("C5", LocalDate.of(1980, 12, 2), true), "100.00"));
    }

    @Test
    @DisplayName("urodzeni 29 lutego mają premię w lutym także w roku nieprzestępnym")
    void leapDayBirthday() {
        assertEquals(20, points("2027-02-10T12:00", new Customer("C6", LocalDate.of(2000, 2, 29), false), "100.00"));
    }
}
