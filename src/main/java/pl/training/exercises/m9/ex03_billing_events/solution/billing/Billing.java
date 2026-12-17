package pl.training.exercises.m9.ex03_billing_events.solution.billing;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m9.ex03_billing_events.Faults;
import pl.training.exercises.m9.ex03_billing_events.solution.events.EventBus;

/** API modułu rozliczeń. Ogłasza opłacenie faktury i nie wie, kto tego słucha. */
public final class Billing {

    private final Map<String, Invoice> invoices = new LinkedHashMap<>();
    private final List<String> cardCharges = new ArrayList<>();
    private final Outbox outbox = new Outbox();
    private final OutboxRelay relay;

    public Billing(EventBus<InvoicePaid> events, Faults faults) {
        relay = new OutboxRelay(outbox, events, faults);
    }

    public String issueInvoice(String email, int amount) {
        if (amount <= 0) {
            return "ERROR: kwota musi byc dodatnia";
        }
        String id = "FV-" + (invoices.size() + 1);
        invoices.put(id, new Invoice(id, email, amount));
        return id;
    }

    public String pay(String invoiceId) {
        Invoice invoice = invoices.get(invoiceId);
        if (invoice == null) {
            return unknown(invoiceId);
        }
        if (invoice.isPaid()) {
            return "ERROR: faktura juz oplacona";
        }
        cardCharges.add(invoice.id() + " " + invoice.amount());
        outbox.add(invoice.pay());
        return "OPLACONO " + invoice.id() + " kwota " + invoice.amount();
    }

    public void deliverEvents() {
        relay.run();
    }

    public String status(String invoiceId) {
        Invoice invoice = invoices.get(invoiceId);
        return invoice == null ? unknown(invoiceId) : invoice.status();
    }

    public List<String> cardCharges() {
        return List.copyOf(cardCharges);
    }

    private static String unknown(String invoiceId) {
        return "ERROR: nieznana faktura " + invoiceId;
    }
}
