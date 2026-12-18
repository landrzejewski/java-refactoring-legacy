package pl.training.exercises.m2.ex04_stock_reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m2.ex04_stock_reservation.solution.ReservationRules;

/** Testy jednostkowe reguły rezerwacji: granice bez plików, w milisekundach. */
@DisplayName("m2/ex04 solution - testy jednostkowe reguły")
final class SolutionReservationRulesTest {
    private final ReservationRules rules = new ReservationRules();

    @Test
    @DisplayName("o jedną sztukę za dużo: odmowa z dostępną liczbą")
    void oneTooMany() {
        var outcome = rules.reserve("C-300", 3, 4);
        assertFalse(outcome.accepted());
        assertEquals("insufficient stock C-300 (3)", outcome.error());
    }

    @Test
    @DisplayName("dokładnie cały stan: przyjęta, zostaje 0, niski stan")
    void exactlyWholeStock() {
        var outcome = rules.reserve("C-300", 3, 3);
        assertTrue(outcome.accepted());
        assertEquals(0, outcome.remaining());
        assertTrue(outcome.lowStock());
    }

    @Test
    @DisplayName("próg niskiego stanu: 5 to jeszcze nie niski, 4 już tak")
    void lowStockBoundary() {
        assertFalse(rules.reserve("A-100", 12, 7).lowStock());
        assertTrue(rules.reserve("A-100", 12, 8).lowStock());
    }
}
