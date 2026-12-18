package pl.training.workshop.m9.s02_tableownership.start.sales;

import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.Database.Row;

/**
 * Sprzedaż: rezerwacje i płatność kartą. Poza swoją tabelą sama nalicza punkty w tabeli programu
 * lojalnościowego, więc zna jego regułę i kolumny.
 */
public final class Sales {
    private final Database database;

    public Sales(Database database) {
        this.database = database;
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
        // sprzedaż zna regułę naliczania punktów i pisze do tabeli programu lojalnościowego
        Row account = database.table("loyalty_points").findOrCreate(booking.text("email"));
        account.set("points", account.number("points") + booking.number("amount") / 10);
        return "PAID " + booking.number("amount");
    }
}
