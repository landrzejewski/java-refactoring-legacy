package pl.training.workshop.m9.s02_tableownership.step1.sales;

import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.Database.Row;
import pl.training.workshop.m9.s02_tableownership.step1.loyalty.Loyalty;

/**
 * Krok 1: jedyny moduł, który zmienia tabelę {@code bookings}. Punkty zmienia przez API {@code Loyalty}.
 *
 * <p>Kolejność w {@code payWithPoints} jest taka jak w start: najpierw status rezerwacji, potem punkty, na końcu
 * zmiana rezerwacji. Dzięki temu „za mało punktów” niczego nie zmienia.
 */
public final class Sales {
    private final Database database;
    private final Loyalty loyalty;

    public Sales(Database database, Loyalty loyalty) {
        this.database = database;
        this.loyalty = loyalty;
    }

    public String book(String email, int amount) {
        var bookings = database.table("bookings");
        String id = "B" + (bookings.size() + 1);
        bookings.findOrCreate(id).set("email", email).set("amount", amount).set("status", "NEW");
        return id;
    }

    public String pay(String bookingId) {
        Row booking = database.table("bookings").find(bookingId);
        if (!"NEW".equals(booking.text("status"))) {
            return "ERROR: " + booking.text("status");
        }
        booking.set("status", "PAID");
        // było: odczyt i zapis loyalty_points prosto w sprzedaży
        loyalty.award(booking.text("email"), booking.number("amount"));
        return "PAID " + booking.number("amount");
    }

    public String payWithPoints(String bookingId) {
        Row booking = database.table("bookings").find(bookingId);
        if (!"NEW".equals(booking.text("status"))) {
            return "ERROR: " + booking.text("status");
        }
        if (!loyalty.spendForFreeTicket(booking.text("email"))) {
            return "ERROR: not enough points";
        }
        booking.set("amount", 0).set("status", "PAID");
        return "PAID WITH POINTS";
    }
}
