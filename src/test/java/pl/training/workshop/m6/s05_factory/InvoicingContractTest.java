package pl.training.workshop.m6.s05_factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Wystawianie faktur opisane przed refaktoryzacją: numeracja, terminy przy stałym zegarze, stawki VAT
 * i kolejność skutków przy błędnych danych. Każdy wariant sceny dziedziczy te same testy.
 */
abstract class InvoicingContractTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-30T10:00:00Z"), ZoneOffset.UTC);
    private static final OrderLine BOOK = new OrderLine("BOOK-1", "BOOK", 2, new BigDecimal("30.00"));
    private static final OrderLine MUG = new OrderLine("MUG-1", "HOME", 1, new BigDecimal("40.00"));

    private int issuedNumbers;
    private final InvoiceNumbers numbers = () -> "FV/2026/%04d".formatted(++issuedNumbers);

    /** Hook wariantu: jak utworzyć realizację zamówień w danym kroku. */
    protected abstract Invoicing newInvoicing(InvoiceNumbers numbers, Clock clock);

    private Invoicing invoicing() {
        return newInvoicing(numbers, CLOCK);
    }

    private static Order order(String id, OrderLine... lines) {
        return new Order(id, List.of(lines), false, false);
    }

    @Nested
    @DisplayName("faktura")
    class StandardInvoice {
        @Test
        @DisplayName("kolejne faktury dostają kolejne numery")
        void consecutiveNumbers() {
            Invoicing invoicing = invoicing();
            assertEquals("FV/2026/0001", invoicing.complete(order("Z1", BOOK)).number());
            assertEquals("FV/2026/0002", invoicing.complete(order("Z2", MUG)).number());
        }

        /** Łapie {@code LocalDate.now()} bez zegara i termin liczony od innej daty niż wystawienie. */
        @Test
        @DisplayName("data wystawienia z zegara, termin płatności 14 dni później")
        void dueInFourteenDays() {
            InvoiceDocument invoice = invoicing().complete(order("Z1", BOOK));
            assertEquals(LocalDate.of(2026, 3, 30), invoice.issued());
            assertEquals(LocalDate.of(2026, 4, 13), invoice.due());
            assertFalse(invoice.proforma());
        }

        @Test
        @DisplayName("same książki: VAT 5%, brutto 63.00")
        void booksOnlyHaveReducedRate() {
            InvoiceDocument invoice = invoicing().complete(order("Z1", BOOK));
            assertEquals(new BigDecimal("0.05"), invoice.taxRate());
            assertEquals(new BigDecimal("63.00"), invoice.gross());
        }

        @Test
        @DisplayName("książka i kubek: VAT 23%, brutto 123.00")
        void mixedOrderHasStandardRate() {
            InvoiceDocument invoice = invoicing().complete(order("Z1", BOOK, MUG));
            assertEquals(new BigDecimal("0.23"), invoice.taxRate());
            assertEquals(new BigDecimal("123.00"), invoice.gross());
        }

        /** Łapie zamianę miejscami dwóch argumentów {@code boolean} przy wprowadzaniu metod tworzących. */
        @Test
        @DisplayName("faktura za opłacone zamówienie jest oznaczona jako zapłacona")
        void prepaidOrderGivesPaidInvoice() {
            InvoiceDocument invoice = invoicing().complete(new Order("Z1", List.of(BOOK), true, false));
            assertTrue(invoice.paid());
            assertFalse(invoice.proforma());
        }
    }

    @Nested
    @DisplayName("pro forma")
    class Proforma {
        @Test
        @DisplayName("pro forma: numer PRO/zamówienie, termin 7 dni, niezapłacona")
        void proformaHasOwnNumberAndShortTerm() {
            InvoiceDocument proforma = invoicing().proforma(order("Z1", MUG));
            assertEquals("PRO/Z1", proforma.number());
            assertEquals(LocalDate.of(2026, 4, 6), proforma.due());
            assertTrue(proforma.proforma());
            assertFalse(proforma.paid());
        }

        @Test
        @DisplayName("pro forma nie zużywa numeru faktury")
        void proformaDoesNotUseInvoiceNumber() {
            Invoicing invoicing = invoicing();
            invoicing.proforma(order("Z1", MUG));
            assertEquals("FV/2026/0001", invoicing.complete(order("Z1", MUG)).number());
        }
    }

    @Nested
    @DisplayName("błędne dane i kolejność skutków")
    class Failures {
        /**
         * Stary kod pobiera numer, zanim faktura sprawdzi pozycje, więc przy pustym zamówieniu numer przepada.
         * Łapie fabrykę, która „rozsądnie” sprawdza pozycje przed {@code numbers.next()}: to zmiana kolejności
         * skutków, czyli zmiana zachowania (slajd „Granice stosowania Fabryki”).
         */
        @Test
        @DisplayName("zamówienie bez pozycji: wyjątek, a następna faktura pomija numer")
        void emptyOrderLosesItsNumber() {
            Invoicing invoicing = invoicing();
            var error = assertThrows(IllegalArgumentException.class, () -> invoicing.complete(order("Z1")));
            assertEquals("invoice without lines", error.getMessage());
            assertEquals("FV/2026/0002", invoicing.complete(order("Z2", BOOK)).number());
        }

        /** Decyzja „kiedy wolno wystawić fakturę” zostaje w realizacji zamówienia, przed fabryką. */
        @Test
        @DisplayName("anulowane zamówienie: wyjątek bez zużycia numeru")
        void cancelledOrderKeepsNumber() {
            Invoicing invoicing = invoicing();
            var error = assertThrows(IllegalStateException.class,
                    () -> invoicing.complete(new Order("Z9", List.of(BOOK), false, true)));
            assertEquals("cannot complete cancelled order Z9", error.getMessage());
            assertEquals("FV/2026/0001", invoicing.complete(order("Z2", BOOK)).number());
        }

        @Test
        @DisplayName("pro forma bez pozycji: ten sam wyjątek")
        void emptyProformaIsRejected() {
            var error = assertThrows(IllegalArgumentException.class, () -> invoicing().proforma(order("Z1")));
            assertEquals("invoice without lines", error.getMessage());
        }
    }
}
