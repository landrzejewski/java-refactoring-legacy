package pl.training.exercises.m3.ex02a_customer_export;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt ćwiczenia m3/ex02a. Wspólny dla start (Twój kod) i solution. Zmiana zlecona przez marketing
 * jest za hookiem {@link #marketingGreetsByFirstName()}: start - nie, solution - tak.
 */
abstract class ExportsContractTest {
    private static final List<Customer> CUSTOMERS = List.of(
            new Customer("Anna", "Nowak", "anna.nowak@example.com", true),
            new Customer("Jan", "Kowalski", "jan.k@example.com", false));

    protected abstract MarketingExport marketing();

    protected abstract GdprReport gdpr();

    /** Hook: czy lista wysyłkowa ma już format „Imię Nazwisko” zamówiony przez marketing. */
    protected boolean marketingGreetsByFirstName() {
        return false;
    }

    @Test
    @DisplayName("marketing: tylko klienci ze zgodą")
    void mailingListOnlyWithConsent() {
        List<String> list = marketing().mailingList(CUSTOMERS);
        String expected = marketingGreetsByFirstName()
                ? "Anna Nowak <anna.nowak@example.com>"
                : "NOWAK, Anna <anna.nowak@example.com>";
        assertEquals(List.of(expected), list);
    }

    /**
     * Pułapka SRP: zmiana formatu dla marketingu zrobiona we wspólnym {@code displayName} zmienia rejestr
     * RODO. Ten test nie zależy od hooka - format rejestru należy do działu prawnego.
     */
    @Test
    @DisplayName("RODO: wszyscy klienci w formacie „NAZWISKO, Imię; e-mail”")
    void gdprRegisterListsEveryone() {
        assertEquals(List.of("NOWAK, Anna; anna.nowak@example.com", "KOWALSKI, Jan; jan.k@example.com"),
                gdpr().dataSubjects(CUSTOMERS));
    }

    @Test
    @DisplayName("RODO: brak zgody marketingowej nie usuwa osoby z rejestru")
    void consentDoesNotMatterForGdpr() {
        assertEquals(1, gdpr().dataSubjects(List.of(CUSTOMERS.get(1))).size());
    }
}
