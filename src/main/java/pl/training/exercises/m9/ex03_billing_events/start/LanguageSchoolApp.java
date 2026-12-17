package pl.training.exercises.m9.ex03_billing_events.start;

import java.util.List;

import pl.training.exercises.m9.ex03_billing_events.Faults;
import pl.training.exercises.m9.ex03_billing_events.LanguageSchoolApi;
import pl.training.exercises.m9.ex03_billing_events.start.billing.Billing;
import pl.training.exercises.m9.ex03_billing_events.start.loyalty.Loyalty;
import pl.training.exercises.m9.ex03_billing_events.start.notifications.Notifications;

/** Składa szkołę z modułów. Testy tworzą ją przez konstruktor. */
public final class LanguageSchoolApp implements LanguageSchoolApi {

    private final Billing billing;
    private final Loyalty loyalty;
    private final Notifications notifications;

    public LanguageSchoolApp(Faults faults) {
        loyalty = new Loyalty(faults);
        notifications = new Notifications();
        billing = new Billing(loyalty, notifications);
        loyalty.connect(billing);
        notifications.connect(billing);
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
        // wszystko dzieje się od razu w pay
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
