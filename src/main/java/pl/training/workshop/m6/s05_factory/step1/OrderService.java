package pl.training.workshop.m6.s05_factory.step1;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import pl.training.workshop.m6.s05_factory.InvoiceDocument;
import pl.training.workshop.m6.s05_factory.InvoiceNumbers;
import pl.training.workshop.m6.s05_factory.Invoicing;
import pl.training.workshop.m6.s05_factory.Order;

/**
 * Krok 1: kod tworzący faktury wyodrębniony do metod {@link #createInvoice(Order)} i
 * {@link #createProforma(Order)} (Extract Method, punkt 4.1). Metody publiczne zostały z tym, co należy
 * do realizacji zamówienia: decyzją, kiedy faktura może zostać wystawiona.
 */
public class OrderService implements Invoicing {
    private final InvoiceNumbers numbers;
    private final Clock clock;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderService(InvoiceNumbers numbers, Clock clock) {
        this.numbers = numbers;
        this.clock = clock;
    }

    @Override
    public InvoiceDocument complete(Order order) {
        if (order.cancelled()) {
            throw new IllegalStateException("cannot complete cancelled order " + order.id());
        }
        return createInvoice(order);
    }

    @Override
    public InvoiceDocument proforma(Order order) {
        return createProforma(order);
    }

    private Invoice createInvoice(Order order) {
        String number = numbers.next();
        LocalDate issued = LocalDate.now(clock);
        LocalDate due = new DueDateCalculator().dueDate(issued, false);
        BigDecimal taxRate = new TaxRateResolver().rateFor(order);
        return new Invoice(number, issued, due, taxRate, order.lines(), false, order.prepaid());
    }

    private Invoice createProforma(Order order) {
        LocalDate issued = LocalDate.now(clock);
        LocalDate due = new DueDateCalculator().dueDate(issued, true);
        BigDecimal taxRate = new TaxRateResolver().rateFor(order);
        return new Invoice("PRO/" + order.id(), issued, due, taxRate, order.lines(), true, false);
    }
}
