package pl.training.workshop.m9.s08_domain_events.start.notifications;

import pl.training.workshop.m9.s08_domain_events.Mailer;

/** Moduł powiadomień: e-maile do klienta. */
public class Notifications {
    private final Mailer mailer;

    public Notifications(Mailer mailer) {
        this.mailer = mailer;
    }

    public void orderPaid(String customerId, String orderId) {
        mailer.send(customerId, "Zamówienie " + orderId + " opłacone");
    }

    public void orderShipped(String customerId, String orderId) {
        mailer.send(customerId, "Zamówienie " + orderId + " wysłane");
    }
}
