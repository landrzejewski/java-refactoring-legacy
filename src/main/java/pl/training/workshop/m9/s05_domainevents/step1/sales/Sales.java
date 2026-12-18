package pl.training.workshop.m9.s05_domainevents.step1.sales;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m9.s05_domainevents.step1.events.EventBus;

/**
 * Krok 1: sprzedaż ogłasza, że bilety opłacono, i nie wie, kto tego słucha. Metody {@code emailOf}
 * i {@code amountOf} zniknęły, bo zdarzenie niesie te dane.
 *
 * <p>Kolejność w {@code pay} jest taka jak w start: karta, zdarzenie, status. Dlatego awaria odbiorcy nadal zostawia
 * obciążoną kartę i status NEW.
 */
public final class Sales {
    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    private final List<String> cardCharges = new ArrayList<>();
    private final EventBus<TicketsPaid> events;

    public Sales(EventBus<TicketsPaid> events) {
        this.events = events;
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
        // synchronicznie: wyjątek odbiorcy wraca tutaj, zanim status zmieni się na PAID
        events.publish(new TicketsPaid(booking.id, booking.email, booking.amount));
        booking.status = "PAID";
        return "PAID " + booking.amount;
    }

    public String status(String bookingId) {
        return bookings.get(bookingId).status;
    }

    public List<String> cardCharges() {
        return List.copyOf(cardCharges);
    }
}
