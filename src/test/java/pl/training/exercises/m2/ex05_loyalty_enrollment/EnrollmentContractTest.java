package pl.training.exercises.m2.ex05_loyalty_enrollment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Testy w rolach - wzorcowa odpowiedź na zadanie. Baza klientów (zarządzana) to fake sprawdzany stanem,
 * bramka SMS (niezarządzana) to szpieg sprawdzany po operacji: dokładnie jeden SMS i dopiero po zapisie.
 */
abstract class EnrollmentContractTest {
    private static final String WELCOME = "Witamy w programie lojalnosciowym! Na start masz 50 pkt.";

    private final EventLog log = new EventLog();
    private final InMemoryCustomerRepository customers = new InMemoryCustomerRepository(log,
            new Customer("K-1", "600100200", false, 20),
            new Customer("K-2", "600300400", true, 300));

    protected abstract Enrollment newEnrollment(CustomerRepository customers, SmsGateway sms);

    private Enrollment enrollment() {
        return newEnrollment(customers, new RecordingSmsGateway(log));
    }

    @Test
    @DisplayName("stan: klient jest członkiem i ma 50 pkt więcej")
    void enrolledCustomerGetsWelcomePoints() {
        enrollment().enroll("K-1");
        assertEquals(new Customer("K-1", "600100200", true, 70), customers.find("K-1"));
    }

    @Test
    @DisplayName("komunikacja: jeden SMS powitalny, dopiero po zapisie klienta")
    void oneSmsAfterSave() {
        enrollment().enroll("K-1");
        assertEquals(List.of("save K-1", "sms 600100200 " + WELCOME), log.events());
    }

    @Test
    @DisplayName("klient już w programie: IllegalStateException, bez SMS, punkty bez zmian")
    void alreadyEnrolled() {
        var error = assertThrows(IllegalStateException.class, () -> enrollment().enroll("K-2"));
        assertEquals("Customer K-2 already enrolled", error.getMessage());
        assertEquals(List.of(), log.events());
        assertEquals(300, customers.find("K-2").points());
    }

    @Test
    @DisplayName("nieznany klient: IllegalArgumentException, bez skutków")
    void unknownCustomer() {
        var error = assertThrows(IllegalArgumentException.class, () -> enrollment().enroll("K-9"));
        assertEquals("Unknown customer: K-9", error.getMessage());
        assertEquals(List.of(), log.events());
    }
}
