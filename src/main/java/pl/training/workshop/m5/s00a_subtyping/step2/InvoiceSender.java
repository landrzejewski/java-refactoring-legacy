package pl.training.workshop.m5.s00a_subtyping.step2;

import pl.training.workshop.m5.s00a_subtyping.Mailbox;

/** Wysyła fakturę klientowi i oznacza ją jako wysłaną. */
public class InvoiceSender {
    private final Mailbox mailbox;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public InvoiceSender(Mailbox mailbox) {
        this.mailbox = mailbox;
    }

    public void send(Invoice invoice) {
        // każdy klient faktury musi pamiętać o archiwum - typ Invoice tego nie wyraża
        if (invoice instanceof ArchivedInvoice) {
            throw new IllegalArgumentException("archived invoice " + invoice.number() + " cannot be sent");
        }
        if (invoice.isSent()) {
            throw new IllegalStateException("invoice " + invoice.number() + " already sent");
        }
        mailbox.send(invoice.customerEmail(), "Faktura " + invoice.number() + " na kwotę " + invoice.total() + " zł");
        invoice.markSent();
    }
}
