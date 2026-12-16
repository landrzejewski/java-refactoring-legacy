package pl.training.workshop.m9.s02_tableownership.start.loyalty;

import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.Database.Row;

public final class Loyalty {
    private static final int FREE_TICKET = 10;

    private final Database database;

    public Loyalty(Database database) {
        this.database = database;
    }

    public int points(String email) {
        return database.table("loyalty_points").findOrCreate(email).number("points");
    }

    public String payWithPoints(String bookingId) {
        Row booking = database.table("bookings").find(bookingId);
        if (!"NEW".equals(booking.text("status"))) {
            return "ERROR: " + booking.text("status");
        }
        Row account = database.table("loyalty_points").findOrCreate(booking.text("email"));
        if (account.number("points") < FREE_TICKET) {
            return "ERROR: not enough points";
        }
        account.set("points", account.number("points") - FREE_TICKET);
        // program lojalnościowy sam zmienia kwotę i status cudzej rezerwacji
        booking.set("amount", 0).set("status", "PAID");
        return "PAID WITH POINTS";
    }
}
