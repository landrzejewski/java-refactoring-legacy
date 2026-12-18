package pl.training.workshop.m4.s06_extract_class.step4;

import pl.training.workshop.m4.s06_extract_class.Messaging;

/** Krok 4: powiadomienia pracują na obiekcie wartości {@code ContactDetails}, a nie na polach zamówienia. */
public class OrderNotifier {
    private final Messaging messaging;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderNotifier(Messaging messaging) {
        this.messaging = messaging;
    }

    public void orderShipped(Order order) {
        ContactDetails contact = order.contact();
        String text = "Zamówienie " + order.id() + " zostało wysłane";
        if (contact.canReceiveSms()) {
            messaging.sms(contact.phone(), text);
        } else {
            messaging.email(contact.email(), text);
        }
        if (contact.marketingConsent()) {
            messaging.email(contact.email(), contact.name() + ", mamy dla Ciebie kod -10% na kolejne zakupy");
        }
    }
}
