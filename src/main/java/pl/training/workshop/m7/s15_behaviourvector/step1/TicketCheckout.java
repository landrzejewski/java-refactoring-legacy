package pl.training.workshop.m7.s15_behaviourvector.step1;

import java.util.Objects;

import pl.training.workshop.m7.s15_behaviourvector.Booking;
import pl.training.workshop.m7.s15_behaviourvector.BookingStatus;

/**
 * Krok 1: Parameterize Constructor z Mailer - maile stają się obserwowalne.
 *
 * Co się zmieniło: zamiast statycznego CinemaMailer.send klasa woła mailer.send, a domyślny
 * konstruktor podaje CinemaMailer::send. Logika płatności jest bez zmian, więc regresja
 * nadal tu jest, ale teraz test ją WIDZI: step1SeesTheRegressionThatResultOnlyTestMissed
 * zapisuje oba maile wysłane po odrzuceniu karty.
 *
 * Dlaczego nie naprawiamy od razu: najpierw test, który pokazuje błąd, potem naprawa
 * pod jego ochroną. Gdyby oba ruchy weszły razem, nie byłoby dowodu, że test łapie regresję.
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
        boolean charged = CardTerminal.charge(card, booking.amount());
        if (charged) {
            booking.markPaid();
        } else {
            mailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
        }
        mailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount()); // regresja: także po odmowie
        return charged ? "OK" : "DECLINED";
    }
}
