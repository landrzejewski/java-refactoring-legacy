package pl.training.workshop.m9.s05_domainevents.step3.sales;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Sprzedaż kończy swoją pracę sama: obciąża kartę, zmienia status i zapisuje zdarzenie do wysłania. */
public final class Sales {
    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    private final List<String> cardCharges = new ArrayList<>();
    private final Outbox outbox;

    public Sales(Outbox outbox) {
        this.outbox = outbox;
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
        // te dwa zapisy to jedna transakcja w bazie
        booking.status = "PAID";
        outbox.add(new TicketsPaid(booking.id, booking.email, booking.amount));
        return "PAID " + booking.amount;
    }

    public String status(String bookingId) {
        return bookings.get(bookingId).status;
    }

    public List<String> cardCharges() {
        return List.copyOf(cardCharges);
    }
}
