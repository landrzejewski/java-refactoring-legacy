package pl.training.workshop.m6.s05_factory.step2;

import java.time.Clock;

import pl.training.workshop.m6.s05_factory.InvoiceDocument;
import pl.training.workshop.m6.s05_factory.InvoiceNumbers;
import pl.training.workshop.m6.s05_factory.Invoicing;
import pl.training.workshop.m6.s05_factory.Order;

/**
 * Realizacja zamówienia dostaje fabrykę przez konstruktor i zachowuje tylko swoją odpowiedzialność: decyzję,
 * kiedy faktura może zostać wystawiona. Fabryka to zwykła zależność, a nie lokalizator usług.
 */
public class OrderService implements Invoicing {
    private final InvoiceFactory invoices;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Składa domyślną fabrykę. */
    public OrderService(InvoiceNumbers numbers, Clock clock) {
        this(new InvoiceFactory(numbers, clock));
    }

    public OrderService(InvoiceFactory invoices) {
        this.invoices = invoices;
    }

    @Override
    public InvoiceDocument complete(Order order) {
        if (order.cancelled()) {
            throw new IllegalStateException("cannot complete cancelled order " + order.id());
        }
        return invoices.create(order);
    }

    @Override
    public InvoiceDocument proforma(Order order) {
        return invoices.createProforma(order);
    }
}
