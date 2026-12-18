package pl.training.exercises.m6.ex17_single_channel.start;

import pl.training.exercises.m6.ex17_single_channel.Mailer;
import pl.training.exercises.m6.ex17_single_channel.OrderNotifications;

/**
 * Start: powiadomienia przez kanał z dostawcy. Wysyłka i anulowanie „próbują SMS-a”, a gdy kanał zgłosi
 * {@code UnsupportedOperationException}, wysyłają e-mail. SMS nigdy nie został wdrożony.
 */
public class OrderNotifier implements OrderNotifications {
    private final NotificationChannel channel;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderNotifier(Mailer mailer) {
        this.channel = ChannelProvider.channelFor(mailer);
    }

    @Override
    public void orderConfirmed(String email, String phone, String orderId) {
        channel.sendEmail(email, "Zamówienie " + orderId, "Dziękujemy za zamówienie " + orderId + ".");
    }

    @Override
    public void orderShipped(String email, String phone, String orderId) {
        try {
            channel.sendSms(phone, "Paczka " + orderId + " w drodze.");
        } catch (UnsupportedOperationException e) {
            channel.sendEmail(email, "Wysyłka " + orderId, "Paczka " + orderId + " w drodze.");
        }
    }

    @Override
    public void orderCancelled(String email, String phone, String orderId) {
        try {
            channel.sendSms(phone, "Zamówienie " + orderId + " anulowane.");
        } catch (UnsupportedOperationException e) {
            channel.sendEmail(email, "Anulowanie " + orderId, "Zamówienie " + orderId + " zostało anulowane.");
        }
    }
}
