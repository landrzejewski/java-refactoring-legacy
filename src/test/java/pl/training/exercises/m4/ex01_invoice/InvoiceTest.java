package pl.training.exercises.m4.ex01_invoice;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class InvoiceTest {

    @Nested
    class Start extends InvoiceContract {
        @Override
        protected InvoiceFormatter formatter() {
            return new pl.training.exercises.m4.ex01_invoice.start.InvoicePrinter();
        }
    }

    @Nested
    class Solution extends InvoiceContract {
        @Override
        protected InvoiceFormatter formatter() {
            return new pl.training.exercises.m4.ex01_invoice.solution.InvoicePrinter();
        }
    }
}
