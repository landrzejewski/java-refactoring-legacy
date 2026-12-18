package pl.training.exercises.m2.ex03_invoice_due_date;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m2/ex03 solution")
final class SolutionTest extends InvoiceContractTest {
    @Override
    protected Invoicing newIssuer(Clock clock) {
        return new pl.training.exercises.m2.ex03_invoice_due_date.solution.InvoiceIssuer(clock);
    }

    /** Kontrakt przechodzi, a test przez refleksję pęka: fałszywy alarm, nie regresja. */
    @Test
    @DisplayName("fałszywy alarm: test przez refleksję nie działa na rozwiązaniu, termin na fakturze ten sam")
    void reflectionTestRaisesFalseAlarm() {
        Invoicing issuer = newIssuer(clockAt(SATURDAY));
        assertThrows(AssertionError.class,
                () -> DueDateReflectionTest.privateDueDate(issuer, LocalDate.of(2026, 3, 7), false));
    }
}
