package pl.training.exercises.m9.ex03_billing_events.start.billing;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m9.ex03_billing_events.start.loyalty.Loyalty;
import pl.training.exercises.m9.ex03_billing_events.start.notifications.Notifications;

public class Billing {

    private final Map<String, Invoice> invoices = new LinkedHashMap<>();
    private final List<String> cardCharges = new ArrayList<>();
    private final Loyalty loyalty;
    private final Notifications notifications;

    public Billing(Loyalty loyalty, Notifications notifications) {
        this.loyalty = loyalty;
        this.notifications = notifications;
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
            return "ERROR: nieznana faktura " + invoiceId;
        }
        if (invoice.status.equals("OPLACONA")) {
            return "ERROR: faktura juz oplacona";
        }
        cardCharges.add(invoice.id + " " + invoice.amount);
        loyalty.awardFor(invoiceId);
        notifications.invoicePaid(invoiceId);
        invoice.status = "OPLACONA";
        return "OPLACONO " + invoice.id + " kwota " + invoice.amount;
    }

    public String status(String invoiceId) {
        Invoice invoice = invoices.get(invoiceId);
        return invoice == null ? "ERROR: nieznana faktura " + invoiceId : invoice.status;
    }

    public String emailOf(String invoiceId) {
        return invoices.get(invoiceId).email;
    }

    public int amountOf(String invoiceId) {
        return invoices.get(invoiceId).amount;
    }

    public List<String> cardCharges() {
        return List.copyOf(cardCharges);
    }
}
