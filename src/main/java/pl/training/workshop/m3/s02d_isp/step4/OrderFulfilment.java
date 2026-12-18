package pl.training.workshop.m3.s02d_isp.step4;

import pl.training.workshop.m3.s02d_isp.Correction;
import pl.training.workshop.m3.s02d_isp.Invoice;
import pl.training.workshop.m3.s02d_isp.InvoiceId;
import pl.training.workshop.m3.s02d_isp.Order;

/** Krok 4: obsługa zamówień zależy tylko od roli {@link InvoiceIssuing}. */
public final class OrderFulfilment {
    private final InvoiceIssuing invoices;

    public OrderFulfilment(InvoiceIssuing invoices) {
        this.invoices = invoices;
    }

    public Invoice fulfil(Order order) {
        return invoices.issue(order);
    }

    public void correct(InvoiceId id, Correction correction) {
        invoices.correct(id, correction);
    }
}
