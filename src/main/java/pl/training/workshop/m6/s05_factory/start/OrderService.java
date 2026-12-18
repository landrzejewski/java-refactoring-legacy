package pl.training.workshop.m6.s05_factory.start;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import pl.training.workshop.m6.s05_factory.InvoiceDocument;
import pl.training.workshop.m6.s05_factory.InvoiceNumbers;
import pl.training.workshop.m6.s05_factory.Invoicing;
import pl.training.workshop.m6.s05_factory.Order;

/**
 * Start: realizacja zamówienia sama składa fakturę z kawałków rozrzuconych po trzech klasach - numer
 * z numeracji, termin z {@link DueDateCalculator}, stawka z {@link TaxRateResolver} (slajd 6.5, Solution
 * Sprawl). Konstruktor {@link Invoice} ma dwa argumenty {@code boolean}, których znaczenia nie widać.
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
        String number = numbers.next();
        LocalDate issued = LocalDate.now(clock);
        LocalDate due = new DueDateCalculator().dueDate(issued, false);
        BigDecimal taxRate = new TaxRateResolver().rateFor(order);
        return new Invoice(number, issued, due, taxRate, order.lines(), false, order.prepaid());
    }

    @Override
    public InvoiceDocument proforma(Order order) {
        LocalDate issued = LocalDate.now(clock);
        LocalDate due = new DueDateCalculator().dueDate(issued, true);
        BigDecimal taxRate = new TaxRateResolver().rateFor(order);
        return new Invoice("PRO/" + order.id(), issued, due, taxRate, order.lines(), true, false);
    }
}
