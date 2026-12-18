package pl.training.exercises.m9.ex08_shipment_events.solution.notifications;

import pl.training.exercises.m9.ex08_shipment_events.Database;
import pl.training.exercises.m9.ex08_shipment_events.Mailer;
import pl.training.exercises.m9.ex08_shipment_events.solution.events.Inbox;
import pl.training.exercises.m9.ex08_shipment_events.solution.shipping.ShipmentDispatched;

/**
 * Moduł powiadomień: e-mail wysyłany wewnątrz transakcji skrzynki odbiorczej. Ponowne dostarczenie zdarzenia nie wyśle
 * drugiego e-maila, a nieudana wysyłka wycofa wpis w skrzynce i zostanie ponowiona. Wyjątek: gdy zatwierdzenie
 * transakcji padnie już po wysłaniu, ponowienie wyśle e-mail drugi raz - skutku zewnętrznego nie da się wycofać.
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

    public void on(ShipmentDispatched event) {
        db.inTransaction("notifications.send", () -> {
            if (inbox.firstDelivery("notifications", event)) {
                mailer.send(event.customerId(),
                        "Paczka do zamówienia " + event.orderId() + " w drodze: " + event.trackingNumber());
            }
        });
    }
}
