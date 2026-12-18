package pl.training.workshop.m9.s08_domain_events.step4.notifications;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.Mailer;
import pl.training.workshop.m9.s08_domain_events.step4.events.DomainEvent;
import pl.training.workshop.m9.s08_domain_events.step4.events.Inbox;
import pl.training.workshop.m9.s08_domain_events.step4.orders.OrderPaid;
import pl.training.workshop.m9.s08_domain_events.step4.orders.OrderShipped;

/**
 * Moduł powiadomień: e-maile do klienta. E-maila nie da się cofnąć, więc wysyłamy go wewnątrz transakcji
 * skrzynki odbiorczej: gdy wysyłka się nie uda, wpis w skrzynce się wycofa i ponowienie wyśle e-mail.
 */
public class Notifications {
    private final Database db;
    private final Inbox inbox;
    private final Mailer mailer;

    public Notifications(Database db, Inbox inbox, Mailer mailer) {
        this.db = db;
        this.inbox = inbox;
        this.mailer = mailer;
    }

    public void on(OrderPaid event) {
        sendOnce(event, event.customerId(), "Zamówienie " + event.orderId() + " opłacone");
    }

    public void on(OrderShipped event) {
        sendOnce(event, event.customerId(), "Zamówienie " + event.orderId() + " wysłane");
    }

    private void sendOnce(DomainEvent event, String to, String text) {
        db.inTransaction("notifications.send", () -> {
            if (inbox.firstDelivery("notifications", event)) {
                mailer.send(to, text);
            }
        });
    }
}
