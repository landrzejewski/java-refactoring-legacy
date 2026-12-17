package pl.training.exercises.m9.ex03_billing_events.solution;

import java.util.List;

import pl.training.exercises.m9.ex03_billing_events.Faults;
import pl.training.exercises.m9.ex03_billing_events.LanguageSchoolApi;
import pl.training.exercises.m9.ex03_billing_events.solution.billing.Billing;
import pl.training.exercises.m9.ex03_billing_events.solution.billing.InvoicePaid;
import pl.training.exercises.m9.ex03_billing_events.solution.events.EventBus;
import pl.training.exercises.m9.ex03_billing_events.solution.loyalty.Loyalty;
import pl.training.exercises.m9.ex03_billing_events.solution.notifications.Notifications;

/** Składa szkołę z modułów. Tylko tutaj wiadomo, kto słucha zdarzeń rozliczeń. */
public final class LanguageSchoolApp implements LanguageSchoolApi {

    private final Billing billing;
    private final Loyalty loyalty;
    private final Notifications notifications = new Notifications();

    public LanguageSchoolApp(Faults faults) {
        EventBus<InvoicePaid> events = new EventBus<>();
        billing = new Billing(events, faults);
        loyalty = new Loyalty(faults);
        events.subscribe(loyalty::on);
        events.subscribe(notifications::on);
    }

    @Override
    public String issueInvoice(String email, int amount) {
        return billing.issueInvoice(email, amount);
    }

    @Override
    public String pay(String invoiceId) {
        return billing.pay(invoiceId);
    }

    @Override
    public void deliverEvents() {
        billing.deliverEvents();
    }

    @Override
    public String status(String invoiceId) {
        return billing.status(invoiceId);
    }

    @Override
    public int points(String email) {
        return loyalty.points(email);
    }

    @Override
    public List<String> mails() {
        return notifications.mails();
    }

    @Override
    public List<String> cardCharges() {
        return billing.cardCharges();
    }
}
