package pl.training.workshop.m9.s02_tableownership.step2.sales;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.Database.Row;
import pl.training.workshop.m9.s02_tableownership.step2.loyalty.Loyalty;

/**
 * Krok 2: jedyny moduł, który zna tabelę {@code bookings}, i do zapisu, i do odczytu. Nowa metoda
 * {@code paidBookings} publikuje odczyt dla raportów.
 *
 * <p>Uwaga: krok dokłada też kolumnę {@code id} w {@code book}, bo rekord {@code PaidBooking} potrzebuje
 * identyfikatora, a dotąd był on tylko kluczem tabeli. Wynik dla klienta się nie zmienia.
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
        // kolumna id dochodzi w tym kroku: potrzebuje jej PaidBooking
        bookings.findOrCreate(id).set("id", id).set("email", email).set("amount", amount).set("status", "NEW");
        return id;
    }

    public String pay(String bookingId) {
        Row booking = database.table("bookings").find(bookingId);
        if (!"NEW".equals(booking.text("status"))) {
            return "ERROR: " + booking.text("status");
        }
        booking.set("status", "PAID");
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

    public List<PaidBooking> paidBookings() {
        List<PaidBooking> paid = new ArrayList<>();
        for (Row booking : database.table("bookings").all()) {
            if ("PAID".equals(booking.text("status"))) {
                paid.add(new PaidBooking(booking.text("id"), booking.number("amount")));
            }
        }
        return paid;
    }
}
