package pl.training.workshop.m9.s08_domain_events.step3.notifications;

import pl.training.workshop.m9.s08_domain_events.Mailer;
import pl.training.workshop.m9.s08_domain_events.step3.orders.OrderPaid;
import pl.training.workshop.m9.s08_domain_events.step3.orders.OrderShipped;

/** Moduł powiadomień: e-maile do klienta. */
public class Notifications {
    private final Mailer mailer;

    public Notifications(Mailer mailer) {
        this.mailer = mailer;
    }

    public void on(OrderPaid event) {
        mailer.send(event.customerId(), "Zamówienie " + event.orderId() + " opłacone");
    }

    public void on(OrderShipped event) {
        mailer.send(event.customerId(), "Zamówienie " + event.orderId() + " wysłane");
    }
}
