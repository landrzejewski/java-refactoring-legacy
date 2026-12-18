package pl.training.exercises.m2.ex03_invoice_due_date;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DOSTARCZONY TEST SPRZĘŻONY - do zastąpienia. Woła prywatne {@code dueDate(LocalDate, boolean)} przez
 * refleksję. Działa tylko na start: po Extract Class pęknie, choć termin na fakturze się nie zmieni.
 * Zadanie: przenieś jego przypadki do testów przez {@code issue(...)} i usuń ten plik.
 */
@DisplayName("m2/ex03 start - test terminu przez refleksję (do zastąpienia)")
final class DueDateReflectionTest {
    static LocalDate privateDueDate(Object issuer, LocalDate issued, boolean business) {
        try {
            Method method = issuer.getClass().getDeclaredMethod("dueDate", LocalDate.class, boolean.class);
            method.setAccessible(true);
            return (LocalDate) method.invoke(issuer, issued, business);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("brak prywatnej metody dueDate: " + e, e);
        }
    }

    @Test
    @DisplayName("prywatne dueDate: sobota -> poniedziałek")
    void saturdayViaReflection() {
        var issuer = new pl.training.exercises.m2.ex03_invoice_due_date.start.InvoiceIssuer(Clock.systemUTC());
        assertEquals(LocalDate.of(2026, 3, 23), privateDueDate(issuer, LocalDate.of(2026, 3, 7), false));
    }
}
