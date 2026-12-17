package pl.training.exercises.m9.ex03_billing_events;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie po wprowadzeniu skrzynki nadawczej: płatność nie zależy od programu lojalnościowego,
 * zdarzenie nie ginie przy awarii i nie jest liczone dwa razy. To świadoma zmiana zachowania
 * (punkty pojawiają się dopiero po dostarczeniu zdarzeń), dlatego te testy nie obejmują kodu startowego.
 */
abstract class BillingOutboxContract {

    private static final String ANNA = "anna@example.com";

    protected abstract LanguageSchoolApi school(Faults faults);

    private final Faults faults = new Faults();
    private LanguageSchoolApi school;

    @BeforeEach
    void openSchool() {
        school = school(faults);
        school.issueInvoice(ANNA, 120);
    }

    @Test
    void pointsAppearAfterDeliveryNotDuringPayment() {
        school.pay("FV-1");

        assertEquals(0, school.points(ANNA));
        school.deliverEvents();
        assertEquals(32, school.points(ANNA));
    }

    @Test
    void paymentSucceedsWhenLoyaltyIsDown() {
        faults.loyaltyDown(true);

        assertEquals("OPLACONO FV-1 kwota 120", school.pay("FV-1"));
        assertDoesNotThrow(school::deliverEvents);
        assertEquals("OPLACONA", school.status("FV-1"));
        assertEquals(List.of("FV-1 120"), school.cardCharges());
        assertEquals(0, school.points(ANNA));
    }

    @Test
    void eventWaitsUntilLoyaltyIsBack() {
        faults.loyaltyDown(true);
        school.pay("FV-1");
        school.deliverEvents();

        faults.loyaltyDown(false);
        school.deliverEvents();

        assertEquals(32, school.points(ANNA));
        assertEquals(List.of("anna@example.com: dziekujemy za wplate 120 zl (FV-1)"), school.mails());
        assertEquals(List.of("FV-1 120"), school.cardCharges());
    }

    @Test
    void eventsKeepOrderOfPaymentsAfterOutage() {
        school.issueInvoice("piotr@example.com", 80);
        faults.loyaltyDown(true);
        school.pay("FV-2");
        school.pay("FV-1");
        school.deliverEvents();

        faults.loyaltyDown(false);
        school.deliverEvents();

        assertEquals(List.of(
                "piotr@example.com: dziekujemy za wplate 80 zl (FV-2)",
                "anna@example.com: dziekujemy za wplate 120 zl (FV-1)"), school.mails());
    }

    @Test
    void eventDeliveredAgainAfterCrashIsCountedOnce() {
        faults.crashBeforeMarking();
        school.pay("FV-1");
        school.deliverEvents();

        school.deliverEvents();

        assertEquals(32, school.points(ANNA));
        assertEquals(1, school.mails().size());
    }
}
