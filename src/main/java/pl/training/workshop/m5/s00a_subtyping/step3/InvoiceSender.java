package pl.training.workshop.m5.s00a_subtyping.step3;

import pl.training.workshop.m5.s00a_subtyping.Mailbox;

/** Wysyła fakturę klientowi i oznacza ją jako wysłaną. */
public class InvoiceSender {
    private final Mailbox mailbox;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public InvoiceSender(Mailbox mailbox) {
        this.mailbox = mailbox;
    }

    public void send(Invoice invoice) {
        if (invoice.isSent()) {
            throw new IllegalStateException("invoice " + invoice.number() + " already sent");
        }
        mailbox.send(invoice.customerEmail(), "Faktura " + invoice.number() + " na kwotę " + invoice.total() + " zł");
        invoice.markSent();
    }
}
