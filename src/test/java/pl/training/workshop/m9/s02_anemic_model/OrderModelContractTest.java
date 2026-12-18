package pl.training.workshop.m9.s02_anemic_model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Reguły zamówienia sprawdzane przez każde wejście: koszyk, panel administracyjny, import, płatność, anulowanie.
 *
 * <p>Dwa kroki sceny świadomie zmieniają zachowanie, więc test rozgałęzia oczekiwania przez hooki:
 * <ul>
 *   <li>{@link #allEntriesEnforceRules()} - od kroku 3 panel i import przestrzegają reguł koszyka. Do tego kroku
 *       testy charakteryzują lukę: panel dopisuje do opłaconego zamówienia, import przekracza limit i nie liczy sumy.</li>
 *   <li>{@link #linesAreReadOnly()} - od kroku 5 {@code getLines()} zwraca widok tylko do odczytu.</li>
 * </ul>
 */
abstract class OrderModelContractTest {
    private static final BigDecimal PRICE = new BigDecimal("19.99");

    /** Hook wariantu: {@code new <wariant>.OrderDeskApp()}. */
    protected abstract OrderDesk newDesk();

    /** Od kroku 3: panel administracyjny i import dodają pozycje przez {@code Order.addLine}. */
    protected boolean allEntriesEnforceRules() {
        return false;
    }

    /** Od kroku 5: {@code getLines()} nie pozwala zmienić zamówienia z pominięciem reguł. */
    protected boolean linesAreReadOnly() {
        return false;
    }

    private final OrderDesk desk = newDesk();

    private String orderWithLines(int lines) {
        String id = desk.open("C1");
        for (int i = 1; i <= lines; i++) {
            desk.addAtCheckout(id, "SKU-" + i, 1, PRICE);
        }
        return id;
    }

    private String paidOrder() {
        String id = orderWithLines(1);
        desk.pay(id);
        return id;
    }

    private static void assertRejected(String message, Executable operation) {
        var error = assertThrows(IllegalStateException.class, operation);
        assertEquals(message, error.getMessage());
    }

    @Nested
    @DisplayName("koszyk - reguły dodawania pozycji")
    class Checkout {
        @Test
        @DisplayName("pozycja zwiększa sumę o cenę razy ilość")
        void lineAddsPriceTimesQuantity() {
            String id = desk.open("C1");
            desk.addAtCheckout(id, "KEY-01", 2, new BigDecimal("19.99"));
            desk.addAtCheckout(id, "MUG-02", 1, new BigDecimal("5.00"));
            assertEquals(new BigDecimal("44.98"), desk.total(id));
            assertEquals(2, desk.lineCount(id));
        }

        @Test
        @DisplayName("20 pozycji wolno, 21. jest odrzucona i nie zmienia zamówienia")
        void twentyFirstLineIsRejected() {
            String id = orderWithLines(20);
            BigDecimal total = desk.total(id);

            assertRejected("order O-1 cannot have more than 20 lines", () -> desk.addAtCheckout(id, "X", 1, PRICE));

            assertEquals(20, desk.lineCount(id));
            assertEquals(total, desk.total(id));
        }

        @Test
        @DisplayName("do opłaconego zamówienia nie można dodać pozycji")
        void paidOrderRejectsLine() {
            String id = paidOrder();
            assertRejected("order O-1 is not open", () -> desk.addAtCheckout(id, "X", 1, PRICE));
        }

        /** Łapie zamianę kolejności sprawdzeń przy przenoszeniu reguł do {@code Order.addLine}. */
        @Test
        @DisplayName("opłacone zamówienie z 20 pozycjami: najpierw błąd etapu, potem limitu")
        void statusIsCheckedBeforeLineLimit() {
            String id = orderWithLines(20);
            desk.pay(id);
            assertRejected("order O-1 is not open", () -> desk.addAtCheckout(id, "X", 1, PRICE));
        }
    }

    @Nested
    @DisplayName("pozostałe wejścia: panel administracyjny i import")
    class OtherEntries {
        @Test
        @DisplayName("panel: do opłaconego zamówienia - start dopisuje (luka), od kroku 3 odrzuca")
        void adminPanelAndPaidOrder() {
            String id = paidOrder();
            if (allEntriesEnforceRules()) {
                assertRejected("order O-1 is not open", () -> desk.addInAdminPanel(id, "X", 1, PRICE));
                assertEquals(1, desk.lineCount(id));
            } else {
                desk.addInAdminPanel(id, "X", 1, PRICE);
                assertEquals(2, desk.lineCount(id));
            }
        }

        @Test
        @DisplayName("panel: anulowane zamówienie jest odrzucone - komunikat zmienia się w kroku 3")
        void adminPanelAndCancelledOrder() {
            String id = desk.open("C1");
            desk.cancel(id);
            String message = allEntriesEnforceRules() ? "order O-1 is not open" : "order O-1 is cancelled";
            assertRejected(message, () -> desk.addInAdminPanel(id, "X", 1, PRICE));
        }

        @Test
        @DisplayName("import: 21. pozycja - start ją przyjmuje (luka), od kroku 3 odrzuca")
        void importAndLineLimit() {
            String id = orderWithLines(20);
            if (allEntriesEnforceRules()) {
                assertRejected("order O-1 cannot have more than 20 lines", () -> desk.addFromImport(id, "X", 1, PRICE));
                assertEquals(20, desk.lineCount(id));
            } else {
                desk.addFromImport(id, "X", 1, PRICE);
                assertEquals(21, desk.lineCount(id));
            }
        }

        @Test
        @DisplayName("import: suma - start jej nie zmienia (luka), od kroku 3 liczy pozycję")
        void importAndTotal() {
            String id = desk.open("C1");
            desk.addFromImport(id, "KEY-01", 3, new BigDecimal("10.00"));
            BigDecimal expected = allEntriesEnforceRules() ? new BigDecimal("30.00") : BigDecimal.ZERO;
            assertEquals(expected, desk.total(id));
        }

        @Test
        @DisplayName("import: do opłaconego zamówienia - start dopisuje (luka), od kroku 3 odrzuca")
        void importAndPaidOrder() {
            String id = paidOrder();
            if (allEntriesEnforceRules()) {
                assertRejected("order O-1 is not open", () -> desk.addFromImport(id, "X", 1, PRICE));
            } else {
                desk.addFromImport(id, "X", 1, PRICE);
                assertEquals(2, desk.lineCount(id));
            }
        }
    }

    @Nested
    @DisplayName("etapy: płatność i anulowanie")
    class Status {
        @Test
        @DisplayName("płatność zmienia etap na PAID")
        void payMovesToPaid() {
            String id = paidOrder();
            assertEquals(OrderStatus.PAID, desk.status(id));
        }

        @Test
        @DisplayName("puste zamówienie nie może być opłacone")
        void emptyOrderCannotBePaid() {
            String id = desk.open("C1");
            assertRejected("order O-1 has no lines", () -> desk.pay(id));
            assertEquals(OrderStatus.OPEN, desk.status(id));
        }

        @Test
        @DisplayName("ponowna płatność jest odrzucona z nazwą bieżącego etapu")
        void secondPaymentIsRejected() {
            String id = paidOrder();
            assertRejected("order O-1 cannot be paid in status PAID", () -> desk.pay(id));
        }

        @Test
        @DisplayName("opłaconego zamówienia nie można anulować")
        void paidOrderCannotBeCancelled() {
            String id = paidOrder();
            assertRejected("paid order O-1 cannot be cancelled", () -> desk.cancel(id));
            assertEquals(OrderStatus.PAID, desk.status(id));
        }

        @Test
        @DisplayName("anulowane zamówienie nie może być opłacone")
        void cancelledOrderCannotBePaid() {
            String id = orderWithLines(1);
            desk.cancel(id);
            assertEquals(OrderStatus.CANCELLED, desk.status(id));
            assertRejected("order O-1 cannot be paid in status CANCELLED", () -> desk.pay(id));
        }
    }

    @Nested
    @DisplayName("składanie zamówienia: zapytanie i polecenie osobno (CQS)")
    class Submit {
        /** Łapie naiwne „ponowne użycie”: zapytanie canSubmit zaimplementowane przez validateAndSave. */
        @Test
        @DisplayName("canSubmit niczego nie zapisuje")
        void canSubmitHasNoSideEffects() {
            String id = orderWithLines(1);
            assertTrue(desk.canSubmit(id));
            assertTrue(desk.canSubmit(id));
            assertEquals(0, desk.submittedCount());
        }

        @Test
        @DisplayName("submit zapisuje kompletne zamówienie")
        void submitSavesCompleteOrder() {
            String id = orderWithLines(1);
            desk.submit(id);
            assertEquals(1, desk.submittedCount());
        }

        @Test
        @DisplayName("puste zamówienie: canSubmit zwraca false, submit zgłasza błąd i nie zapisuje")
        void emptyOrderIsNotSubmitted() {
            String id = desk.open("C1");
            assertFalse(desk.canSubmit(id));
            assertRejected("order O-1 cannot be submitted", () -> desk.submit(id));
            assertEquals(0, desk.submittedCount());
        }

        @Test
        @DisplayName("anulowane zamówienie nie może być złożone")
        void cancelledOrderIsNotSubmitted() {
            String id = orderWithLines(1);
            desk.cancel(id);
            assertFalse(desk.canSubmit(id));
            assertRejected("order O-1 cannot be submitted", () -> desk.submit(id));
        }
    }

    @Nested
    @DisplayName("kolekcja pozycji")
    class Lines {
        /**
         * Getter kolekcji omija wszystkie reguły: pozycja dopisana przez {@code getLines().add} nie zmienia sumy
         * i nie jest sprawdzana. Od kroku 5 kolekcja jest widokiem tylko do odczytu.
         */
        @Test
        @DisplayName("getLines().add - start omija reguły i sumę, od kroku 5 rzuca UnsupportedOperationException")
        void exposedLinesBypassRulesUntilEncapsulated() {
            String id = paidOrder();
            @SuppressWarnings("unchecked")
            List<Object> lines = (List<Object>) desk.exposedLines(id);
            Object line = lines.getFirst();
            if (linesAreReadOnly()) {
                assertThrows(UnsupportedOperationException.class, () -> lines.add(line));
                assertEquals(1, desk.lineCount(id));
            } else {
                lines.add(line);
                assertEquals(2, desk.lineCount(id));
                assertEquals(PRICE, desk.total(id));
            }
        }

        @Test
        @DisplayName("lista pozycji pokazuje pozycje dodane później")
        void exposedLinesReflectLaterChanges() {
            String id = desk.open("C1");
            List<?> lines = desk.exposedLines(id);
            desk.addAtCheckout(id, "KEY-01", 1, PRICE);
            assertEquals(1, lines.size());
        }
    }
}
