package pl.training.exercises.m9.ex03_billing_events;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie rozliczeń, punktów i powiadomień, gdy nic się nie psuje. Te same testy uruchamia {@link BillingTest}
 * na kodzie startowym i na rozwiązaniu. Po każdej płatności test wywołuje deliverEvents(): w starcie nic ono
 * nie robi, a w rozwiązaniu dostarcza zdarzenia ze skrzynki nadawczej.
 */
abstract class BillingContract {

    private static final String ANNA = "anna@example.com";
    private static final String PIOTR = "piotr@example.com";

    protected abstract LanguageSchoolApi school(Faults faults);

    private LanguageSchoolApi school;

    @BeforeEach
    void openSchool() {
        school = school(new Faults());
    }

    private String payAndDeliver(String invoiceId) {
        String result = school.pay(invoiceId);
        school.deliverEvents();
        return result;
    }

    @Test
    void invoicesAreNumberedAndStartUnpaid() {
        assertEquals("FV-1", school.issueInvoice(ANNA, 120));
        assertEquals("FV-2", school.issueInvoice(PIOTR, 80));
        assertEquals("WYSTAWIONA", school.status("FV-1"));
    }

    @Test
    void invoiceNeedsPositiveAmount() {
        assertEquals("ERROR: kwota musi byc dodatnia", school.issueInvoice(ANNA, 0));
        assertEquals("FV-1", school.issueInvoice(ANNA, 1));
    }

    @Test
    void paymentChargesCardAndMarksInvoicePaid() {
        school.issueInvoice(ANNA, 120);

        assertEquals("OPLACONO FV-1 kwota 120", payAndDeliver("FV-1"));
        assertEquals("OPLACONA", school.status("FV-1"));
        assertEquals(List.of("FV-1 120"), school.cardCharges());
    }

    @Test
    void paymentIsAnnouncedByMail() {
        school.issueInvoice(ANNA, 120);
        school.issueInvoice(PIOTR, 80);

        payAndDeliver("FV-2");
        payAndDeliver("FV-1");

        assertEquals(List.of(
                "piotr@example.com: dziekujemy za wplate 80 zl (FV-2)",
                "anna@example.com: dziekujemy za wplate 120 zl (FV-1)"), school.mails());
    }

    @ParameterizedTest(name = "wpłata {0} zł -> {1} pkt")
    @CsvSource({
            "9,   20",
            "10,  21",
            "129, 32",
            "130, 33"})
    void pointForEveryFullTenZlotysPlusBonusForFirstPayment(int amount, int expectedPoints) {
        school.issueInvoice(ANNA, amount);

        payAndDeliver("FV-1");

        assertEquals(expectedPoints, school.points(ANNA));
    }

    @Test
    void bonusOnlyForFirstPaymentOfEachStudent() {
        school.issueInvoice(ANNA, 120);
        school.issueInvoice(ANNA, 45);
        school.issueInvoice(PIOTR, 30);

        payAndDeliver("FV-1");
        payAndDeliver("FV-2");
        payAndDeliver("FV-3");

        assertEquals(36, school.points(ANNA));
        assertEquals(23, school.points(PIOTR));
    }

    @Test
    void unpaidInvoiceGivesNothing() {
        school.issueInvoice(ANNA, 120);
        school.deliverEvents();

        assertEquals(0, school.points(ANNA));
        assertEquals(List.of(), school.mails());
        assertEquals(List.of(), school.cardCharges());
    }

    @Test
    void invoiceCanBePaidOnlyOnce() {
        school.issueInvoice(ANNA, 120);
        payAndDeliver("FV-1");

        assertEquals("ERROR: faktura juz oplacona", payAndDeliver("FV-1"));
        assertEquals(List.of("FV-1 120"), school.cardCharges());
        assertEquals(32, school.points(ANNA));
        assertEquals(1, school.mails().size());
    }

    @Test
    void repeatedDeliveryChangesNothing() {
        school.issueInvoice(ANNA, 120);
        payAndDeliver("FV-1");

        school.deliverEvents();
        school.deliverEvents();

        assertEquals(32, school.points(ANNA));
        assertEquals(1, school.mails().size());
    }

    @Test
    void unknownInvoiceIsReported() {
        assertEquals("ERROR: nieznana faktura FV-7", school.pay("FV-7"));
        assertEquals("ERROR: nieznana faktura FV-7", school.status("FV-7"));
        assertEquals(List.of(), school.cardCharges());
    }
}
