package pl.training.exercises.m9.ex08_shipment_events.start.notifications;

import pl.training.exercises.m9.ex08_shipment_events.Mailer;

/** Moduł powiadomień. */
public class Notifications {
    private final Mailer mailer;

    public Notifications(Mailer mailer) {
        this.mailer = mailer;
    }

    public void parcelOnTheWay(String customerId, String orderId, String trackingNumber) {
        mailer.send(customerId, "Paczka do zamówienia " + orderId + " w drodze: " + trackingNumber);
    }
}
