package pl.training.exercises.m2.ex03_invoice_due_date.solution;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import pl.training.exercises.m2.ex03_invoice_due_date.Invoice;
import pl.training.exercises.m2.ex03_invoice_due_date.Invoicing;

/**
 * Rozwiązanie: termin płatności liczy {@link PaymentTerms}. Prywatnego {@code dueDate} już nie ma, więc test
 * wołający je przez refleksję przestał działać - zachowanie jest to samo (fałszywy alarm).
 */
public class InvoiceIssuer implements Invoicing {
    private final Clock clock;
    private final PaymentTerms terms = new PaymentTerms();
    private int seq;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public InvoiceIssuer(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Invoice issue(String orderId, BigDecimal amount, boolean businessCustomer) {
        LocalDate today = LocalDate.now(clock);
        seq++;
        return new Invoice("FV/" + today.getYear() + "/" + seq, orderId, amount, today,
                terms.dueDate(today, businessCustomer));
    }
}
