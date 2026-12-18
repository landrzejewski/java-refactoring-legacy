package pl.training.workshop.m7.s15_behaviourvector.step2;

import java.util.Objects;

import pl.training.workshop.m7.s15_behaviourvector.Booking;
import pl.training.workshop.m7.s15_behaviourvector.BookingStatus;

/**
 * Krok 2: naprawa regresji pod ochroną testu z kroku 1.
 *
 * Co się zmieniło: potwierdzenie "Bilety oplacone" wróciło do gałęzi sukcesu, a gałąź odmowy
 * wysyła tylko "Platnosc odrzucona". To zmiana zachowania (naprawa błędu), nie refaktoryzacja,
 * więc osobny commit.
 *
 * Bez zmian: wynik metody w każdym przypadku (S15ResultOnlyTest nadal zielony) i kolejność:
 * najpierw obciążenie, potem zmiana statusu, potem mail. Na następny krok zostaje obciążenie
 * karty, którego test wciąż nie widzi.
 */
public final class TicketCheckout {
    private final Mailer mailer;

    public TicketCheckout() {
        this(CinemaMailer::send);
    }

    public TicketCheckout(Mailer mailer) {
        this.mailer = Objects.requireNonNull(mailer, "mailer");
    }

    public String pay(Booking booking, String card) {
        Objects.requireNonNull(card, "card");
        if (booking.status() != BookingStatus.NEW) {
            return "ERROR: status " + booking.status();
        }
        if (CardTerminal.charge(card, booking.amount())) {
            booking.markPaid();
            mailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
            return "OK";
        }
        mailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
        return "DECLINED";
    }
}
