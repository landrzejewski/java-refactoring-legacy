package pl.training.workshop.m9.s05_domainevents.start.sales;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s05_domainevents.start.loyalty.Loyalty;
import pl.training.workshop.m9.s05_domainevents.start.notifications.Notifications;

/**
 * Sprzedaż zna każdy moduł, który chce wiedzieć o płatności, i czeka, aż wszystkie skończą pracę.
 * Każdy nowy zainteresowany (np. statystyki) wymaga zmiany w tej klasie.
 *
 * <p>Dlaczego to boli: kolejność w {@code pay} jest stała. Karta jest obciążana na początku, status zmienia się na
 * końcu, a pomiędzy wołane są cudze moduły. Wyjątek z programu lojalnościowego zostawia obciążoną kartę i rezerwację
 * w stanie NEW, więc klient może zapłacić drugi raz.
 */
public final class Sales {
    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    private final List<String> cardCharges = new ArrayList<>();
    private final Loyalty loyalty;
    private final Notifications notifications;

    public Sales(Loyalty loyalty, Notifications notifications) {
        this.loyalty = loyalty;
        this.notifications = notifications;
    }

    public String book(String email, int amount) {
        String id = "B" + (bookings.size() + 1);
        bookings.put(id, new Booking(id, email, amount));
        return id;
    }

    public String pay(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (!booking.status.equals("NEW")) {
            return "ERROR: " + booking.status;
        }
        cardCharges.add(booking.id + " " + booking.amount);
        // wyjątek stąd przerywa płatność po obciążeniu karty
        loyalty.awardFor(bookingId);
        notifications.ticketsPaid(booking.email, booking.id);
        booking.status = "PAID";
        return "PAID " + booking.amount;
    }

    public String status(String bookingId) {
        return bookings.get(bookingId).status;
    }

    /** Potrzebne programowi lojalnościowemu: stąd zależność w obie strony. */
    public String emailOf(String bookingId) {
        return bookings.get(bookingId).email;
    }

    public int amountOf(String bookingId) {
        return bookings.get(bookingId).amount;
    }

    public List<String> cardCharges() {
        return List.copyOf(cardCharges);
    }
}
