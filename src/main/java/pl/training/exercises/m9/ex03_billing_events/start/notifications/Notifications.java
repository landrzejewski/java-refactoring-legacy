package pl.training.exercises.m9.ex03_billing_events.start.notifications;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m9.ex03_billing_events.start.billing.Billing;

public class Notifications {

    private final List<String> mails = new ArrayList<>();
    private Billing billing;

    public void connect(Billing billing) {
        this.billing = billing;
    }

    public void invoicePaid(String invoiceId) {
        mails.add(billing.emailOf(invoiceId) + ": dziekujemy za wplate " + billing.amountOf(invoiceId)
                + " zl (" + invoiceId + ")");
    }

    public List<String> mails() {
        return List.copyOf(mails);
    }
}
