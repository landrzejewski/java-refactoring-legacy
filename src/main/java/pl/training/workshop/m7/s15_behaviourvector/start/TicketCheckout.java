package pl.training.workshop.m7.s15_behaviourvector.start;

import java.util.Objects;

import pl.training.workshop.m7.s15_behaviourvector.Booking;
import pl.training.workshop.m7.s15_behaviourvector.BookingStatus;

/**
 * Start: płatność za bilety, kod po "porządkach" kolegi.
 *
 * Co się stało: kolega zobaczył wysyłkę maila w gałęzi sukcesu i uznał ją za fragment
 * do wyciągnięcia za if (Consolidate Duplicate Conditional Fragments). Ale ten fragment
 * nie był powtórzony w obu gałęziach. Teraz potwierdzenie "Bilety oplacone" dostaje także
 * klient z odrzuconą kartą, i to zaraz po mailu "Platnosc odrzucona".
 *
 * Dlaczego nikt tego nie zauważył: S15ResultOnlyTest sprawdza tylko wynik metody (OK, DECLINED,
 * ERROR) i jest zielony. Maile i obciążenia idą przez statyczne klasy, których test nie widzi.
 * Regresja przeszła, bo test obserwował jeden wymiar zachowania z kilku.
 */
public final class TicketCheckout {
    public String pay(Booking booking, String card) {
        Objects.requireNonNull(card, "card");
        if (booking.status() != BookingStatus.NEW) {
            return "ERROR: status " + booking.status();
        }
        boolean charged = CardTerminal.charge(card, booking.amount());
        if (charged) {
            booking.markPaid();
        } else {
            CinemaMailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
        }
        CinemaMailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
        return charged ? "OK" : "DECLINED";
    }
}
