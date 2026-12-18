package pl.training.exercises.m6.ex17_single_channel.solution;

import pl.training.exercises.m6.ex17_single_channel.Mailer;
import pl.training.exercises.m6.ex17_single_channel.OrderNotifications;

/**
 * Rozwiązanie: bez dostawcy, bez interfejsu kanału i bez metod, które tylko zgłaszały
 * {@code UnsupportedOperationException}. Kanał e-mail był przelotką do {@link Mailer}, więc został wklejony
 * (Inline Class). Gałęzie „spróbuj SMS-a, a jak się nie da, to e-mail” zawsze kończyły się e-mailem -
 * zostaje tylko ta ścieżka.
 *
 * <p>{@link Mailer} zostaje: to port do infrastruktury i szew dla testów, a nie wzorzec „na zapas”.
 */
public class OrderNotifier implements OrderNotifications {
    private final Mailer mailer;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderNotifier(Mailer mailer) {
        this.mailer = mailer;
    }

    @Override
    public void orderConfirmed(String email, String phone, String orderId) {
        mailer.send(email, "Zamówienie " + orderId, "Dziękujemy za zamówienie " + orderId + ".");
    }

    @Override
    public void orderShipped(String email, String phone, String orderId) {
        mailer.send(email, "Wysyłka " + orderId, "Paczka " + orderId + " w drodze.");
    }

    @Override
    public void orderCancelled(String email, String phone, String orderId) {
        mailer.send(email, "Anulowanie " + orderId, "Zamówienie " + orderId + " zostało anulowane.");
    }
}
