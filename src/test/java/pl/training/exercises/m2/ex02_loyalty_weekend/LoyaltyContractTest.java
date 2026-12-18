package pl.training.exercises.m2.ex02_loyalty_weekend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Punkty lojalnościowe. Testy istniejących reguł nie zmieniają się w kapeluszu refaktoryzacji. Nowa reguła
 * weekendowa ma osobny test sterowany hookiem {@link #doublesOnWeekend()} - zmiana zachowania, osobny commit.
 */
abstract class LoyaltyContractTest {
    private static final LocalDate FRIDAY = LocalDate.of(2026, 12, 18);
    private static final LocalDate SATURDAY = LocalDate.of(2026, 12, 19);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 20);
    private static final LocalDate SINGLES_DAY_ON_SATURDAY = LocalDate.of(2028, 11, 11);
    private static final LocalDate SINGLES_DAY_ON_WEDNESDAY = LocalDate.of(2026, 11, 11);

    protected abstract Loyalty newLoyalty();

    /** Hook: czy wariant ma już regułę weekendową (kapelusz funkcji). */
    protected boolean doublesOnWeekend() {
        return false;
    }

    private int points(String amount, LocalDate day, boolean regular) {
        return newLoyalty().pointsFor(new BigDecimal(amount), day, regular);
    }

    @Test
    @DisplayName("daty testowe: piątek, sobota, niedziela, 11.11 w sobotę i w środę")
    void calendarIsWhatWeThink() {
        assertEquals(DayOfWeek.FRIDAY, FRIDAY.getDayOfWeek());
        assertEquals(DayOfWeek.SATURDAY, SATURDAY.getDayOfWeek());
        assertEquals(DayOfWeek.SUNDAY, SUNDAY.getDayOfWeek());
        assertEquals(DayOfWeek.SATURDAY, SINGLES_DAY_ON_SATURDAY.getDayOfWeek());
        assertEquals(DayOfWeek.WEDNESDAY, SINGLES_DAY_ON_WEDNESDAY.getDayOfWeek());
    }

    @Test
    @DisplayName("1 pkt za każde PEŁNE 10 zł (129.99 -> 12)")
    void onePointPerFullTenZlotys() {
        assertEquals(12, points("129.99", FRIDAY, false));
    }

    @Test
    @DisplayName("stały klient podwójnie (129.99 -> 24)")
    void regularCustomerDoubles() {
        assertEquals(24, points("129.99", FRIDAY, true));
    }

    @Test
    @DisplayName("11 listopada potrójnie (100.00 -> 30), stały klient 60")
    void singlesDayTriples() {
        assertEquals(30, points("100.00", SINGLES_DAY_ON_WEDNESDAY, false));
        assertEquals(60, points("100.00", SINGLES_DAY_ON_WEDNESDAY, true));
    }

    /** Łapie mnożenie kampanii przez siebie (x3 * x2 = x6) po dodaniu reguły weekendowej. */
    @Test
    @DisplayName("11 listopada w sobotę: x3, a nie x6 - kampanie się nie sumują")
    void singlesDayOnWeekendIsNotStacked() {
        assertEquals(30, points("100.00", SINGLES_DAY_ON_SATURDAY, false));
    }

    /**
     * Błąd znaleziony w trakcie refaktoryzacji przygotowawczej: regulamin obiecuje co najmniej 1 pkt za
     * każde opłacone zamówienie, a kod daje 0 dla kwot poniżej 10 zł. Utrwalony, zgłoszony, nie naprawiany.
     */
    @Test
    @DisplayName("ZNANY BŁĄD: zamówienie za 9.99 daje 0 pkt (regulamin: minimum 1) - zgłoszony, nie naprawiany")
    void knownBug_orderBelowTenGetsZeroPoints() {
        assertEquals(0, points("9.99", FRIDAY, false));
    }

    @Test
    @DisplayName("weekend: przed funkcją jak w tygodniu, po funkcji podwójnie (także dla stałego klienta)")
    void weekend() {
        if (doublesOnWeekend()) {
            assertEquals(20, points("100.00", SATURDAY, false));
            assertEquals(20, points("100.00", SUNDAY, false));
            assertEquals(40, points("100.00", SATURDAY, true));
        } else {
            assertEquals(10, points("100.00", SATURDAY, false));
            assertEquals(10, points("100.00", SUNDAY, false));
            assertEquals(20, points("100.00", SATURDAY, true));
        }
    }

    @Test
    @DisplayName("piątek to jeszcze nie weekend")
    void fridayIsNotWeekend() {
        assertEquals(10, points("100.00", FRIDAY, false));
    }
}
