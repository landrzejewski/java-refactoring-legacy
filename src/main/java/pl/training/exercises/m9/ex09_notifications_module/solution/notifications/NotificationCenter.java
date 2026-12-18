package pl.training.exercises.m9.ex09_notifications_module.solution.notifications;

import java.util.List;

import pl.training.exercises.m9.ex09_notifications_module.solution.common.DomainEvents;
import pl.training.exercises.m9.ex09_notifications_module.solution.common.Mailer;
import pl.training.exercises.m9.ex09_notifications_module.solution.customers.Contact;
import pl.training.exercises.m9.ex09_notifications_module.solution.customers.CustomerService;
import pl.training.exercises.m9.ex09_notifications_module.solution.orders.OrderPaid;
import pl.training.exercises.m9.ex09_notifications_module.solution.orders.OrderPlaced;
import pl.training.exercises.m9.ex09_notifications_module.solution.orders.OrderShipped;

/**
 * Moduł powiadomień po czterech etapach: własny pakiet, własna tabela, reakcja na zdarzenia zamówień zamiast
 * wywołań, ukryte wnętrze. Kontakt pobiera od właściciela danych klientów w chwili wysyłki.
 */
public class NotificationCenter {
    private final NotificationLog log = new NotificationLog();
    private final CustomerService customers;

    public NotificationCenter(CustomerService customers, DomainEvents events) {
        this.customers = customers;
        events.subscribe(OrderPlaced.class, this::onOrderPlaced);
        events.subscribe(OrderPaid.class, this::onOrderPaid);
        events.subscribe(OrderShipped.class, this::onOrderShipped);
    }

    public List<String> history(String customerId) {
        return log.historyOf(customerId);
    }

    private void onOrderPlaced(OrderPlaced event) {
        email(customers.contactOf(event.customerId()),
                "Zamowienie " + event.orderId() + " przyjete, do zaplaty " + event.total() + " zl");
    }

    private void onOrderPaid(OrderPaid event) {
        email(customers.contactOf(event.customerId()),
                "Platnosc za " + event.orderId() + " przyjeta: " + event.total() + " zl");
    }

    /** Wysyłka: SMS, jeśli klient ma telefon, w przeciwnym razie e-mail. */
    private void onOrderShipped(OrderShipped event) {
        Contact contact = customers.contactOf(event.customerId());
        String text = "Paczka " + event.orderId() + " w drodze (" + event.carrier() + ")";
        if (contact.hasPhone()) {
            Mailer.sms(contact.phone(), text);
            log.add(contact.customerId(), "SMS", contact.phone(), text);
        } else {
            email(contact, text);
        }
    }

    private void email(Contact contact, String subject) {
        Mailer.email(contact.email(), subject);
        log.add(contact.customerId(), "EMAIL", contact.email(), subject);
    }
}
