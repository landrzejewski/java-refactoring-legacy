package pl.training.workshop.m4.s06_extract_class.start;

import pl.training.workshop.m4.s06_extract_class.Messaging;

/** Start: powiadomienia. Sam ustala, czy klient może dostać SMS - z danych kontaktowych zamówienia. */
public class OrderNotifier {
    private final Messaging messaging;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderNotifier(Messaging messaging) {
        this.messaging = messaging;
    }

    public void orderShipped(Order order) {
        String phone = order.customerPhone();
        String text = "Zamówienie " + order.id() + " zostało wysłane";
        if (phone != null && !phone.isBlank()) {
            messaging.sms(phone, text);
        } else {
            messaging.email(order.customerEmail(), text);
        }
        if (order.marketingConsent()) {
            messaging.email(order.customerEmail(), order.customerName() + ", mamy dla Ciebie kod -10% na kolejne zakupy");
        }
    }
}
