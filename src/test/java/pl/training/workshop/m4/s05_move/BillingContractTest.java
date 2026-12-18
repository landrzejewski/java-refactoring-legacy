package pl.training.workshop.m4.s05_move;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Zaległości i przypomnienia zapisane przed przeniesieniem metody i pola (slajdy 4.5). Wspólne dla start
 * i każdego kroku. Faktura FV/1 klienta z 14-dniowym terminem: wystawiona 1 marca, termin 15 marca.
 */
abstract class BillingContractTest {
    private static final LocalDate ISSUED = LocalDate.of(2026, 3, 1);
    private static final LocalDate DUE = LocalDate.of(2026, 3, 15);

    private final EventLog log = new EventLog();
    private Billing billing;

    protected abstract Billing newBilling(Mailer mailer);

    @BeforeEach
    void setUp() {
        billing = newBilling((to, text) -> log.record("mail " + to + ": " + text));
        billing.addCustomer("K-1", "anna@example.com", 14);
        billing.addCustomer("K-2", "jan@example.com", 30);
        billing.issueInvoice("FV/1", "K-1", ISSUED, new BigDecimal("1200.00"));
        billing.issueInvoice("FV/2", "K-2", ISSUED, new BigDecimal("80.50"));
    }

    @Test
    @DisplayName("w dniu terminu faktura nie jest zaległa, dzień później już tak (isBefore, nie !isAfter)")
    void dueDateItselfIsNotOverdue() {
        assertFalse(billing.isOverdue("FV/1", DUE));
        assertTrue(billing.isOverdue("FV/1", DUE.plusDays(1)));
    }

    @Test
    @DisplayName("opłacona faktura nie jest zaległa nawet po terminie")
    void paidInvoiceIsNotOverdue() {
        billing.markPaid("FV/1", DUE.plusDays(3));
        assertFalse(billing.isOverdue("FV/1", DUE.plusDays(10)));
    }

    /**
     * Łapie przeniesienie bez zachowania obsługi {@code null}: serwis zwracał {@code false} dla brakującej
     * faktury, a {@code invoice.isOverdue(today)} na {@code null} rzuca NPE.
     */
    @Test
    @DisplayName("nieznany numer faktury: nie jest zaległa i nie ma NPE")
    void unknownInvoiceIsNotOverdue() {
        assertFalse(assertDoesNotThrow(() -> billing.isOverdue("FV/404", DUE.plusDays(1))));
    }

    @Test
    @DisplayName("przypomnienia idą tylko do zaległych, z terminem w treści")
    void remindersOnlyForOverdueInvoices() {
        billing.remindAll(List.of("FV/1", "FV/2"), DUE.plusDays(1));
        assertEquals(List.of("mail anna@example.com: Przypomnienie: faktura FV/1 na 1200.00 zł, termin minął 2026-03-15"),
                log.events());
    }

    /** Ta sama pułapka co {@link #unknownInvoiceIsNotOverdue()}, tym razem w pętli koordynatora. */
    @Test
    @DisplayName("nieznany numer na liście przypomnień jest pominięty bez NPE")
    void unknownInvoiceOnReminderListIsSkipped() {
        assertDoesNotThrow(() -> billing.remindAll(Arrays.asList("FV/404", "FV/1"), DUE.plusDays(1)));
        assertEquals(1, log.count("mail anna@example.com"));
    }

    /**
     * Łapie przeniesienie pola przez referencję do klienta ({@code customer.agreement().paymentTermDays()}):
     * nowa umowa przesunęłaby wtedy termin faktury wystawionej na starych warunkach. Zmienia się znaczenie
     * danych, więc to już nie refaktoryzacja (slajd „Dane wspólne i trwałe przy przenoszeniu pola”).
     */
    @Test
    @DisplayName("zmiana umowy po wystawieniu nie zmienia terminu wystawionej faktury")
    void agreementChangeDoesNotMoveExistingDueDate() {
        billing.changePaymentTerm("K-1", 30);
        assertTrue(billing.isOverdue("FV/1", DUE.plusDays(1)));
    }

    @Test
    @DisplayName("faktura wystawiona po zmianie umowy ma nowy termin")
    void newInvoiceUsesNewAgreement() {
        billing.changePaymentTerm("K-1", 30);
        billing.issueInvoice("FV/3", "K-1", ISSUED, new BigDecimal("15.00"));
        assertFalse(billing.isOverdue("FV/3", DUE.plusDays(1)));
        assertTrue(billing.isOverdue("FV/3", ISSUED.plusDays(31)));
    }
}
