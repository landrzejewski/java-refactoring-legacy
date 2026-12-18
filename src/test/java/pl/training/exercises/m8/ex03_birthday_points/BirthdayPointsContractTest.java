package pl.training.exercises.m8.ex03_birthday_points;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt punktów sprzed nowej reguły. Commity przygotowawcze mają przejść go bez zmian. Klient urodził się
 * w marcu, a zakup jest w grudniu, więc nowa reguła nie ma tu wpływu.
 */
abstract class BirthdayPointsContractTest {
    protected static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");

    /** Hook: punkt wejścia {@code LoyaltyProgram.create(clock)}. */
    protected abstract LoyaltyPoints program(Clock clock);

    protected int points(String warsawDateTime, Customer customer, String amount) {
        Clock clock = Clock.fixed(LocalDateTime.parse(warsawDateTime).atZone(WARSAW).toInstant(), WARSAW);
        return program(clock).pointsFor(customer, new BigDecimal(amount));
    }

    private static final Customer ANNA = new Customer("C1", LocalDate.of(1990, 3, 14), false);
    private static final Customer BARTEK = new Customer("C2", LocalDate.of(1985, 3, 1), true);

    @Test
    @DisplayName("1 punkt za każde pełne 10 zł")
    void pointPerFullTenZloty() {
        assertEquals(9, points("2026-12-18T10:00", ANNA, "99.99"));
        assertEquals(10, points("2026-12-18T10:00", ANNA, "100.00"));
    }

    @Test
    @DisplayName("stały klient: punkty podwajane po zaokrągleniu w dół - 15 zł to 2, nie 3")
    void regularDoublesPointsNotAmount() {
        assertEquals(2, points("2026-12-18T10:00", BARTEK, "15.00"));
    }

    @Test
    @DisplayName("klient bez daty urodzenia dostaje zwykłe punkty")
    void customerWithoutBirthDate() {
        assertEquals(4, points("2026-12-18T10:00", new Customer("C3", null, false), "45.00"));
    }
}
