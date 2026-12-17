package pl.training.exercises.m9.ex03_billing_events.solution.loyalty;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import pl.training.exercises.m9.ex03_billing_events.Faults;
import pl.training.exercises.m9.ex03_billing_events.solution.billing.InvoicePaid;

/** Odbiorca idempotentny: drugie dostarczenie tego samego zdarzenia niczego nie zmienia. */
public final class Loyalty {

    private static final int ZLOTYS_PER_POINT = 10;
    private static final int FIRST_PAYMENT_BONUS = 20;

    private final Map<String, Integer> points = new HashMap<>();
    private final Set<String> processedInvoices = new HashSet<>();
    private final Faults faults;

    public Loyalty(Faults faults) {
        this.faults = faults;
    }

    public void on(InvoicePaid event) {
        if (processedInvoices.contains(event.invoiceId())) {
            return;
        }
        faults.checkLoyalty();
        int earned = event.amount() / ZLOTYS_PER_POINT;
        if (!points.containsKey(event.email())) {
            earned += FIRST_PAYMENT_BONUS;
        }
        points.merge(event.email(), earned, Integer::sum);
        processedInvoices.add(event.invoiceId());
    }

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }
}
