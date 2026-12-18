package pl.training.workshop.m6.s11_command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie panelu zaplecza zapisane PRZED wprowadzeniem Polecenia: odpowiedź dla każdej akcji, skutki
 * u odbiorców (w kolejności), błędy walidacji oraz - najważniejsze dla mapy poleceń - dopasowanie nazwy
 * bez względu na wielkość liter i odpowiedź dla nazwy nieznanej i {@code null}.
 */
abstract class BackOfficeContractTest {
    final FakeBackend backend = new FakeBackend();

    /** Hook wariantu: punkt wejścia danego kroku. */
    protected abstract BackOffice newBackOffice(Orders orders, Payments payments, Invoices invoices);

    private String handle(String action, Map<String, String> params) {
        return newBackOffice(backend, backend, backend).handle(action, params);
    }

    @Nested
    @DisplayName("CREATE_ORDER")
    class CreateOrder {
        @Test
        @DisplayName("tworzy zamówienie z przyciętych danych i odpowiada jego numerem")
        void createsOrder() {
            assertEquals("created ZAM-1", handle("CREATE_ORDER", Map.of("customer", " Jan ", "sku", "BOOK-1", "qty", "2")));
            assertEquals(List.of("create ZAM-1 Jan BOOK-1 x2"), backend.log.events());
        }

        @Test
        @DisplayName("brak ilości oznacza 1 sztukę")
        void missingQuantityMeansOne() {
            handle("CREATE_ORDER", Map.of("customer", "Jan", "sku", "MUG-1"));
            assertEquals(List.of("create ZAM-1 Jan MUG-1 x1"), backend.log.events());
        }

        @Test
        @DisplayName("brak klienta i ilość 0 to błędy walidacji, bez tworzenia zamówienia")
        void validationErrors() {
            assertEquals("error: customer required", handle("CREATE_ORDER", Map.of("sku", "MUG-1")));
            assertEquals("error: sku required", handle("CREATE_ORDER", Map.of("customer", "Jan")));
            assertEquals("error: quantity must be positive",
                    handle("CREATE_ORDER", Map.of("customer", "Jan", "sku", "MUG-1", "qty", "0")));
            assertEquals(List.of(), backend.log.events());
        }

        @Test
        @DisplayName("ilość, która nie jest liczbą, kończy się NumberFormatException (błąd zachowany)")
        void nonNumericQuantityThrows() {
            assertThrows(NumberFormatException.class,
                    () -> handle("CREATE_ORDER", Map.of("customer", "Jan", "sku", "MUG-1", "qty", "dwa")));
        }
    }

    @Nested
    @DisplayName("CANCEL_ORDER")
    class CancelOrder {
        @Test
        @DisplayName("nowe zamówienie: anulowanie bez zwrotu")
        void cancelsNewOrderWithoutRefund() {
            backend.given("ZAM-1", "NEW");
            assertEquals("cancelled ZAM-1", handle("CANCEL_ORDER", Map.of("orderId", "ZAM-1")));
            assertEquals(List.of("cancel ZAM-1"), backend.log.events());
        }

        @Test
        @DisplayName("opłacone zamówienie: najpierw zwrot, potem anulowanie")
        void refundsPaidOrderBeforeCancelling() {
            backend.given("ZAM-1", "PAID");
            handle("CANCEL_ORDER", Map.of("orderId", "ZAM-1"));
            assertEquals(List.of("refund ZAM-1", "cancel ZAM-1"), backend.log.events());
        }

        @Test
        @DisplayName("wysłane i nieistniejące zamówienie: błąd bez skutków")
        void rejectsShippedAndUnknownOrders() {
            backend.given("ZAM-1", "SHIPPED");
            assertEquals("error: cannot cancel ZAM-1 in state SHIPPED", handle("CANCEL_ORDER", Map.of("orderId", "ZAM-1")));
            assertEquals("error: no order ZAM-9", handle("CANCEL_ORDER", Map.of("orderId", "ZAM-9")));
            assertEquals(List.of(), backend.log.events());
        }
    }

    @Nested
    @DisplayName("ISSUE_INVOICE")
    class IssueInvoice {
        @Test
        @DisplayName("opłacone zamówienie dostaje fakturę")
        void issuesInvoiceForPaidOrder() {
            backend.given("ZAM-1", "PAID");
            assertEquals("invoice FV/2026/0001", handle("ISSUE_INVOICE", Map.of("orderId", "ZAM-1")));
        }

        @Test
        @DisplayName("nieopłacone zamówienie: błąd bez faktury")
        void rejectsUnpaidOrder() {
            backend.given("ZAM-1", "NEW");
            assertEquals("error: order ZAM-1 not paid", handle("ISSUE_INVOICE", Map.of("orderId", "ZAM-1")));
            assertEquals(0, backend.log.count("invoice"));
        }
    }

    @Nested
    @DisplayName("dopasowanie nazwy akcji")
    class Dispatch {
        /** Łapie: mapę bez normalizacji klucza - stary warunek używał {@code equalsIgnoreCase}. */
        @Test
        @DisplayName("nazwa małymi literami działa: cancel_order")
        void lowerCaseNameWorks() {
            backend.given("ZAM-1", "NEW");
            assertEquals("cancelled ZAM-1", handle("cancel_order", Map.of("orderId", "ZAM-1")));
        }

        /**
         * Łapie: normalizację {@code toUpperCase()} bez {@code Locale.ROOT}. W tureckich ustawieniach regionalnych
         * małe „i” staje się „İ” (z kropką), więc {@code "issue_invoice"} nie trafia w klucz {@code ISSUE_INVOICE}.
         */
        @Test
        @DisplayName("issue_invoice działa także przy tureckich ustawieniach regionalnych")
        void lowerCaseNameWorksInTurkishLocale() {
            backend.given("ZAM-1", "PAID");
            Locale previous = Locale.getDefault();
            try {
                Locale.setDefault(Locale.forLanguageTag("tr-TR"));
                assertEquals("invoice FV/2026/0001", handle("issue_invoice", Map.of("orderId", "ZAM-1")));
            } finally {
                Locale.setDefault(previous);
            }
        }

        @Test
        @DisplayName("nieznana nazwa: dotychczasowa odpowiedź unknown action")
        void unknownNameKeepsOldAnswer() {
            assertEquals("unknown action: FOO", handle("FOO", Map.of()));
        }

        /** Łapie: {@code Map.of(...).get(null)} i {@code name.toUpperCase(...)} - oba rzucają NullPointerException. */
        @Test
        @DisplayName("nazwa null: odpowiedź unknown action: null, a nie NullPointerException")
        void nullNameIsUnknownAction() {
            assertEquals("unknown action: null", handle(null, Map.of()));
        }

        /** Łapie: „ulepszoną” normalizację z {@code strip()} - stary kod nie przycinał nazwy. */
        @Test
        @DisplayName("nazwa ze spacją na końcu to nieznana akcja")
        void nameWithTrailingSpaceIsUnknown() {
            assertEquals("unknown action: CANCEL_ORDER ", handle("CANCEL_ORDER ", Map.of("orderId", "ZAM-1")));
        }
    }
}
