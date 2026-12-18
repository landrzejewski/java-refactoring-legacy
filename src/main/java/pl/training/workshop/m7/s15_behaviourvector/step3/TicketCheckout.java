package pl.training.workshop.m7.s15_behaviourvector.step3;

import java.util.Objects;

import pl.training.workshop.m7.s15_behaviourvector.Booking;
import pl.training.workshop.m7.s15_behaviourvector.BookingStatus;

/**
 * Krok 3 (rozwiązanie): drugi seam - PaymentGateway - i pełny wektor zachowania.
 *
 * Co się zmieniło: obciążenie karty idzie przez PaymentGateway z konstruktora. Test zapisuje
 * maile i obciążenia do JEDNEGO dziennika, więc widzi też ich kolejność. Domyślny konstruktor
 * składa CinemaMailer::send i CardTerminal::charge, czyli to samo co wcześniej.
 *
 * Wektor zachowania tej metody to: wynik albo wyjątek (typ i komunikat), efekty uboczne
 * w kolejności (obciążenie, potem mail), stan rezerwacji po operacji (PAID albo NEW)
 * oraz brak efektów przy błędzie (rezerwacja już opłacona, brak karty).
 * Test, który widzi wszystkie te wymiary, nie przepuści regresji z start.
 */
public final class TicketCheckout {
    private final Mailer mailer;
    private final PaymentGateway gateway;

    public TicketCheckout() {
        this(CinemaMailer::send, CardTerminal::charge);
    }

    public TicketCheckout(Mailer mailer, PaymentGateway gateway) {
        this.mailer = Objects.requireNonNull(mailer, "mailer");
        this.gateway = Objects.requireNonNull(gateway, "gateway");
    }

    public String pay(Booking booking, String card) {
        Objects.requireNonNull(card, "card");
        if (booking.status() != BookingStatus.NEW) {
            return "ERROR: status " + booking.status();
        }
        if (gateway.charge(card, booking.amount())) {
            booking.markPaid();
            mailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
            return "OK";
        }
        mailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
        return "DECLINED";
    }
}
