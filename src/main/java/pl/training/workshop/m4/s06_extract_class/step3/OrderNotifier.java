package pl.training.workshop.m4.s06_extract_class.step3;

import pl.training.workshop.m4.s06_extract_class.Messaging;

/** Krok 3: powiadomienia pytają zamówienie, czy klient może dostać SMS, zamiast liczyć to samemu. */
public class OrderNotifier {
    private final Messaging messaging;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderNotifier(Messaging messaging) {
        this.messaging = messaging;
    }

    public void orderShipped(Order order) {
        String text = "Zamówienie " + order.id() + " zostało wysłane";
        if (order.canReceiveSms()) {
            messaging.sms(order.customerPhone(), text);
        } else {
            messaging.email(order.customerEmail(), text);
        }
        if (order.marketingConsent()) {
            messaging.email(order.customerEmail(), order.customerName() + ", mamy dla Ciebie kod -10% na kolejne zakupy");
        }
    }
}
