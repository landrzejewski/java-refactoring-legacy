package pl.training.workshop.m3.s02d_isp.step3;

import pl.training.workshop.m3.s02d_isp.Correction;
import pl.training.workshop.m3.s02d_isp.Invoice;
import pl.training.workshop.m3.s02d_isp.InvoiceId;
import pl.training.workshop.m3.s02d_isp.Order;

/** Obsługa zamówień: wystawia i koryguje faktury. Zależy od całego {@link InvoiceService}. */
public final class OrderFulfilment {
    private final InvoiceService invoices;

    public OrderFulfilment(InvoiceService invoices) {
        this.invoices = invoices;
    }

    public Invoice fulfil(Order order) {
        return invoices.issue(order);
    }

    public void correct(InvoiceId id, Correction correction) {
        invoices.correct(id, correction);
    }
}
