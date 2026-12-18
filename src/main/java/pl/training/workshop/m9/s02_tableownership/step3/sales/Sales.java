package pl.training.workshop.m9.s02_tableownership.step3.sales;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s02_tableownership.Database.Row;
import pl.training.workshop.m9.s02_tableownership.step3.Schema;
import pl.training.workshop.m9.s02_tableownership.step3.loyalty.Loyalty;

/** Krok 3: ta sama logika co w kroku 2, ale moduł widzi tylko swój {@link Schema} z tabelą {@code bookings}. */
public final class Sales {
    private final Schema schema;
    private final Loyalty loyalty;

    public Sales(Schema schema, Loyalty loyalty) {
        this.schema = schema;
        this.loyalty = loyalty;
    }

    public String book(String email, int amount) {
        var bookings = schema.table("bookings");
        String id = "B" + (bookings.size() + 1);
        bookings.findOrCreate(id).set("id", id).set("email", email).set("amount", amount).set("status", "NEW");
        return id;
    }

    public String pay(String bookingId) {
        Row booking = schema.table("bookings").find(bookingId);
        if (!"NEW".equals(booking.text("status"))) {
            return "ERROR: " + booking.text("status");
        }
        booking.set("status", "PAID");
        loyalty.award(booking.text("email"), booking.number("amount"));
        return "PAID " + booking.number("amount");
    }

    public String payWithPoints(String bookingId) {
        Row booking = schema.table("bookings").find(bookingId);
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
        for (Row booking : schema.table("bookings").all()) {
            if ("PAID".equals(booking.text("status"))) {
                paid.add(new PaidBooking(booking.text("id"), booking.number("amount")));
            }
        }
        return paid;
    }
}
