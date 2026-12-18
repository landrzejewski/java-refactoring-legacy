package pl.training.workshop.m5.s00a_subtyping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Faktura sprzedaży, faktura archiwalna i ich klienci. Wspólne dla start i wszystkich kroków.
 *
 * <p>Grupa „kontrakt faktury” to test kontraktowy ze slajdu „Podtyp behawioralny i zasada podstawienia Liskov”:
 * jeden zestaw testów napisany dla typu bazowego, uruchamiany dla KAŻDEGO obiektu, który system pozwala
 * traktować jak fakturę. Obiekty są wołane przez typ bazowy ({@link InvoiceOperations}, a wysyłka przez
 * {@code InvoiceSender.send(Invoice)}), nie przez swoją klasę.
 */
abstract class SubtypingContractTest {
    private static final List<BigDecimal> LINES = List.of(new BigDecimal("100.00"), new BigDecimal("23.00"));

    private final EventLog log = new EventLog();
    private final Mailbox mailbox = (to, subject) -> log.record("mail " + to + ": " + subject);

    /** Hook wariantu: {@code new Billing(mailbox)}. */
    protected abstract BillingOperations newBilling(Mailbox mailbox);

    /** Hook wariantu: {@code new Invoice(...)}. */
    protected abstract InvoiceOperations newInvoice(String number, String customerEmail, List<BigDecimal> lineAmounts);

    /** Hook wariantu: {@code new ArchivedInvoice(...)}. Zwracany obiekt może (start) albo nie (krok 3) być fakturą. */
    protected abstract ArchiveEntry newArchivedInvoice(String number, int fiscalYear, List<BigDecimal> lineAmounts);

    /** Hook wariantu: {@code new InvoiceSender(mailbox).send((Invoice) invoice)} - wywołanie przez typ bazowy. */
    protected abstract void send(InvoiceOperations invoice, Mailbox mailbox);

    /**
     * Znane naruszenie kontraktu faktury w danym wariancie albo {@code null}. To odpowiednik {@code @Disabled}
     * z powodem: dopóki {@code ArchivedInvoice extends Invoice}, test kontraktowy dla wszystkich podtypów nie
     * może przejść, a refaktoryzacja nie zmienia zachowania, więc wariant nie może tego naprawić inaczej niż
     * przez usunięcie podtypowania (krok 3).
     */
    protected String knownContractViolation() {
        return null;
    }

    /** Wszystkie obiekty, które system pozwala przekazać tam, gdzie oczekiwana jest faktura. */
    private List<InvoiceOperations> everyInvoiceSubtype() {
        List<InvoiceOperations> invoices = new ArrayList<>();
        invoices.add(newInvoice("FV/2026/12/1", "jan@example.com", LINES));
        if (newArchivedInvoice("A/2019/7", 2019, LINES) instanceof InvoiceOperations archivedAsInvoice) {
            invoices.add(archivedAsInvoice);
        }
        return invoices;
    }

    @Nested
    @DisplayName("faktura sprzedaży")
    class SalesInvoice {
        @Test
        @DisplayName("total to suma pozycji")
        void totalSumsLines() {
            assertEquals(new BigDecimal("123.00"), newInvoice("FV/1", "jan@example.com", LINES).total());
        }

        @Test
        @DisplayName("korekta zmienia total o swoją kwotę")
        void correctionChangesTotal() {
            InvoiceOperations invoice = newInvoice("FV/1", "jan@example.com", LINES);
            invoice.correct(new BigDecimal("-23.00"));
            assertEquals(new BigDecimal("100.00"), invoice.total());
        }

        @Test
        @DisplayName("wysyłka idzie na adres klienta i oznacza fakturę jako wysłaną")
        void sendingMailsCustomerAndMarksSent() {
            InvoiceOperations invoice = newInvoice("FV/1", "jan@example.com", LINES);
            send(invoice, mailbox);
            assertTrue(invoice.isSent());
            assertEquals(List.of("mail jan@example.com: Faktura FV/1 na kwotę 123.00 zł"), log.events());
        }

        @Test
        @DisplayName("drugiej wysyłki nie ma - wyjątek z numerem faktury")
        void secondSendIsRejected() {
            InvoiceOperations invoice = newInvoice("FV/1", "jan@example.com", LINES);
            send(invoice, mailbox);
            var error = assertThrows(IllegalStateException.class, () -> send(invoice, mailbox));
            assertEquals("invoice FV/1 already sent", error.getMessage());
            assertEquals(1, log.count("mail"));
        }
    }

    @Nested
    @DisplayName("archiwum")
    class Archive {
        @Test
        @DisplayName("faktura archiwalna liczy total tak samo jak sprzedażowa (wspólny kod)")
        void archivedTotalSumsLines() {
            assertEquals(new BigDecimal("123.00"), newArchivedInvoice("A/2019/7", 2019, LINES).total());
        }

        @Test
        @DisplayName("raport archiwum sumuje tylko faktury archiwalne z danego roku")
        void archiveTotalCountsOnlyArchiveOfThatYear() {
            BillingOperations billing = newBilling(mailbox);
            billing.issue("FV/1", "jan@example.com", LINES);
            billing.importArchived("A/2019/7", 2019, LINES);
            billing.importArchived("A/2019/8", 2019, List.of(new BigDecimal("10.00")));
            billing.importArchived("A/2020/1", 2020, List.of(new BigDecimal("99.99")));
            assertEquals(new BigDecimal("133.00"), billing.archiveTotal(2019));
        }

        /** Łapie naiwny ruch: usunięcie filtra {@code instanceof} z pętli, gdy archiwum leży jeszcze w rejestrze faktur. */
        @Test
        @DisplayName("wysyłka zaległych faktur pomija archiwum")
        void sendPendingSkipsArchive() {
            BillingOperations billing = newBilling(mailbox);
            billing.issue("FV/1", "jan@example.com", LINES);
            billing.importArchived("A/2019/7", 2019, LINES);
            billing.issue("FV/2", "ewa@example.com", List.of(new BigDecimal("49.90")));
            assertEquals(2, billing.sendPending());
            assertEquals(List.of(
                    "mail jan@example.com: Faktura FV/1 na kwotę 123.00 zł",
                    "mail ewa@example.com: Faktura FV/2 na kwotę 49.90 zł"), log.events());
            assertEquals(0, billing.sendPending());
        }

        /**
         * Dopóki archiwalna faktura jest podtypem {@code Invoice}, kompilator pozwala ją wysłać, a błąd wychodzi
         * dopiero w czasie działania. Od kroku 3 takiego wywołania nie da się napisać, więc test jest pomijany.
         */
        @Test
        @DisplayName("archiwalna przekazana jako Invoice: odrzucona dopiero w czasie działania")
        void archivedPassedAsInvoiceIsRejectedOnlyAtRuntime() {
            ArchiveEntry archived = newArchivedInvoice("A/2019/7", 2019, LINES);
            assumeTrue(archived instanceof InvoiceOperations,
                    "ArchivedInvoice nie jest już fakturą - wysłania nie da się skompilować");
            var error = assertThrows(IllegalArgumentException.class, () -> send((InvoiceOperations) archived, mailbox));
            assertEquals("archived invoice A/2019/7 cannot be sent", error.getMessage());
            assertEquals(List.of(), log.events());
        }
    }

    @Nested
    @DisplayName("kontrakt faktury dla każdego podtypu (Liskov)")
    class InvoiceContract {
        @Test
        @DisplayName("korekta przez typ bazowy zmienia total każdego podtypu")
        void correctionWorksForEverySubtype() {
            assumeTrue(knownContractViolation() == null, knownContractViolation());
            for (InvoiceOperations invoice : everyInvoiceSubtype()) {
                BigDecimal before = invoice.total();
                invoice.correct(new BigDecimal("-3.00"));
                assertEquals(before.subtract(new BigDecimal("3.00")), invoice.total(), invoice.number());
            }
        }

        @Test
        @DisplayName("każdy podtyp da się wysłać przez InvoiceSender.send(Invoice)")
        void everySubtypeCanBeSent() {
            assumeTrue(knownContractViolation() == null, knownContractViolation());
            for (InvoiceOperations invoice : everyInvoiceSubtype()) {
                send(invoice, mailbox);
                assertTrue(invoice.isSent(), invoice.number());
            }
        }
    }
}
