package pl.training.workshop.m7.s03_breakresponsibilities.step3;

import java.util.Objects;

import pl.training.workshop.m7.s03_breakresponsibilities.BookingRequest;
import pl.training.workshop.m7.s03_breakresponsibilities.Outbox;

/**
 * Treść i wysyłka potwierdzenia rezerwacji - właściciel: marketing (krok 3, Extract Class).
 *
 * Jedyna klasa, która pisze do Outbox. Dostaje gotowy wynik wyceny (Pricing), więc nie liczy
 * niczego drugi raz. Tekst wiadomości jest identyczny jak w start.
 */
final class BookingNotifier {
    private final Outbox outbox;

    BookingNotifier(Outbox outbox) {
        this.outbox = Objects.requireNonNull(outbox, "outbox");
    }

    void bookingConfirmed(BookingRequest request, Pricing pricing) {
        String text = "Rezerwacja " + request.seats().size() + " miejsc";
        if (pricing.vipSeats() > 0) {
            text = text + " (VIP: " + pricing.vipSeats() + ")";
        }
        outbox.send(request.email(), text + ", do zaplaty " + pricing.total());
    }
}
