package pl.training.workshop.m3.s11_dip.start.app;

import pl.training.workshop.m3.s11_dip.Reservation;
import pl.training.workshop.m3.s11_dip.start.infra.SmtpMailSender;

/**
 * Start: przypadek użycia (polityka) "potwierdź rezerwację". Sam tworzy klienta SMTP w
 * inicjalizatorze pola, składa nagłówki MIME i interpretuje kody odpowiedzi SMTP.
 * <p>Problem: import i przepływ sterowania biegną w tę samą stronę, {@code app -> infra}. Polityka zna
 * host, port, format MIME i znaczenie kodu "250". Zmiana kanału na SMS albo innej biblioteki
 * pocztowej wymaga edycji reguły biznesowej.
 * <p>Dlaczego to boli: tej klasy nie da się przetestować bez "wysłania maila", a jej testy psują się
 * przy każdej zmianie technicznej, choć reguła (rezerwacja musi mieć miejsca, treść wiadomości) się
 * nie zmieniła.
 * <p>Gdzie patrzeć: narysuj strzałki importów i strzałki wywołań między {@code app} i {@code infra}.
 * Czego ta polityka naprawdę potrzebuje, opisane jej językiem?
 */
public final class ConfirmReservation {
    private final SmtpMailSender mail = new SmtpMailSender("smtp.kino.pl", 25); // polityka sama wybiera technologię

    public String confirm(Reservation reservation) {
        if (reservation.seats() < 1) {
            throw new IllegalArgumentException("rezerwacja bez miejsc");
        }
        String message = "Rezerwacja: " + reservation.title() + ", " + reservation.start()
                + ", miejsc: " + reservation.seats() + ". Zaplac w ciagu 15 minut.";
        String mime = "To: " + reservation.email() + "\r\nSubject: Rezerwacja\r\n\r\n" + message;
        String reply = mail.send(reservation.email(), mime);
        if (!reply.startsWith("250")) {
            throw new IllegalStateException("SMTP odrzucil: " + reply);
        }
        return "potwierdzono: " + reservation.email();
    }
}
