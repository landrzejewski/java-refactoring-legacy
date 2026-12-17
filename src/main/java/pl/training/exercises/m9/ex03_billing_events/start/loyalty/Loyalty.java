package pl.training.exercises.m9.ex03_billing_events.start.loyalty;

import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m9.ex03_billing_events.Faults;
import pl.training.exercises.m9.ex03_billing_events.start.billing.Billing;

public class Loyalty {

    private static final int ZLOTYS_PER_POINT = 10;
    private static final int FIRST_PAYMENT_BONUS = 20;

    private final Map<String, Integer> points = new HashMap<>();
    private final Faults faults;
    private Billing billing;

    public Loyalty(Faults faults) {
        this.faults = faults;
    }

    public void connect(Billing billing) {
        this.billing = billing;
    }

    public void awardFor(String invoiceId) {
        faults.checkLoyalty();
        String email = billing.emailOf(invoiceId);
        int earned = billing.amountOf(invoiceId) / ZLOTYS_PER_POINT;
        if (!points.containsKey(email)) {
            earned += FIRST_PAYMENT_BONUS;
        }
        points.merge(email, earned, Integer::sum);
    }

    public int points(String email) {
        return points.getOrDefault(email, 0);
    }
}
