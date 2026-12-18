package pl.training.exercises.m2.ex03_invoice_due_date;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Faktury testowane przez publiczne miejsce testowania: {@code issue(...)} i daty na wystawionej fakturze.
 * Grupa {@link DueDate} to wzorcowa odpowiedź na zadanie - spróbuj napisać ją sam, zanim tu zajrzysz.
 */
abstract class InvoiceContractTest {
    static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
    static final LocalDate MONDAY = LocalDate.of(2026, 3, 2);
    static final LocalDate SATURDAY = LocalDate.of(2026, 3, 7);
    static final LocalDate SUNDAY = LocalDate.of(2026, 3, 8);
    static final LocalDate THURSDAY = LocalDate.of(2026, 2, 26);
    static final LocalDate FRIDAY = LocalDate.of(2026, 3, 6);

    protected abstract Invoicing newIssuer(Clock clock);

    static Clock clockAt(LocalDate day) {
        return Clock.fixed(day.atTime(10, 0).atZone(WARSAW).toInstant(), WARSAW);
    }

    private Invoice issueOn(LocalDate day, boolean business) {
        return newIssuer(clockAt(day)).issue("ZAM-7", new BigDecimal("199.00"), business);
    }

    @Test
    @DisplayName("daty testowe są tymi dniami tygodnia, za które je uważamy")
    void calendarIsWhatWeThink() {
        assertEquals(DayOfWeek.MONDAY, MONDAY.getDayOfWeek());
        assertEquals(DayOfWeek.SATURDAY, SATURDAY.getDayOfWeek());
        assertEquals(DayOfWeek.SUNDAY, SUNDAY.getDayOfWeek());
        assertEquals(DayOfWeek.THURSDAY, THURSDAY.getDayOfWeek());
        assertEquals(DayOfWeek.FRIDAY, FRIDAY.getDayOfWeek());
    }

    @Test
    @DisplayName("numer FV/rok/kolejny, data wystawienia z zegara, kwota i zamówienie bez zmian")
    void numberingAndIssueDate() {
        Invoicing issuer = newIssuer(clockAt(MONDAY));
        Invoice first = issuer.issue("ZAM-7", new BigDecimal("199.00"), false);
        Invoice second = issuer.issue("ZAM-8", new BigDecimal("10.00"), true);
        assertEquals("FV/2026/1", first.number());
        assertEquals("FV/2026/2", second.number());
        assertEquals(MONDAY, first.issueDate());
        assertEquals("ZAM-7", first.orderId());
        assertEquals(new BigDecimal("199.00"), first.amount());
    }

    @Nested
    @DisplayName("termin płatności (miejsce testowania: data na wystawionej fakturze)")
    class DueDate {
        @Test
        @DisplayName("klient indywidualny: 14 dni (poniedziałek -> poniedziałek)")
        void consumerFourteenDays() {
            assertEquals(LocalDate.of(2026, 3, 16), issueOn(MONDAY, false).dueDate());
        }

        @Test
        @DisplayName("firma: 30 dni (2026-03-02 -> 2026-04-01)")
        void businessThirtyDays() {
            assertEquals(LocalDate.of(2026, 4, 1), issueOn(MONDAY, true).dueDate());
        }

        @Test
        @DisplayName("termin w sobotę przesuwa się o 2 dni na poniedziałek")
        void saturdayMovesToMonday() {
            assertEquals(LocalDate.of(2026, 3, 23), issueOn(SATURDAY, false).dueDate());
        }

        @Test
        @DisplayName("termin w niedzielę przesuwa się o 1 dzień na poniedziałek")
        void sundayMovesToMonday() {
            assertEquals(LocalDate.of(2026, 3, 23), issueOn(SUNDAY, false).dueDate());
        }

        @Test
        @DisplayName("termin w piątek zostaje (granica weekendu)")
        void fridayStays() {
            assertEquals(LocalDate.of(2026, 3, 20), issueOn(FRIDAY, false).dueDate());
        }

        @Test
        @DisplayName("firma z terminem w sobotę: 2026-03-28 -> 2026-03-30")
        void businessSaturdayMovesToMonday() {
            assertEquals(LocalDate.of(2026, 3, 30), issueOn(THURSDAY, true).dueDate());
        }
    }
}
