package pl.training.exercises.m9.ex03_billing_events.solution.notifications;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.exercises.m9.ex03_billing_events.solution.billing.InvoicePaid;

/** Odbiorca idempotentny: za jedną wpłatę wysyła jeden mail, nawet gdy zdarzenie przyjdzie dwa razy. */
public final class Notifications {

    private final List<String> mails = new ArrayList<>();
    private final Set<String> processedInvoices = new HashSet<>();

    public void on(InvoicePaid event) {
        if (processedInvoices.add(event.invoiceId())) {
            mails.add(event.email() + ": dziekujemy za wplate " + event.amount() + " zl (" + event.invoiceId() + ")");
        }
    }

    public List<String> mails() {
        return List.copyOf(mails);
    }
}
