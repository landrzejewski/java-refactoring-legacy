package pl.training.workshop.m7.s01_breakdependencies.start;

import java.time.Duration;
import java.time.LocalDateTime;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/**
 * Start: zadanie wysyła przypomnienie e-mail na 2 godziny przed seansem
 * i oznacza rezerwację jako przypomnianą.
 *
 * Co jest nie tak: metoda run() sama sięga po trzy rzeczy z zewnątrz, a jej sygnatura
 * nic o nich nie mówi.
 * - new LegacyDatabase() - konstruktor łączy się z produkcyjną bazą,
 * - LocalDateTime.now() - wynik zależy od chwili uruchomienia,
 * - ReminderMailer.send(...) - wywołanie statyczne, którego test nie przechwyci.
 *
 * Dlaczego to boli: tej klasy nie da się uruchomić w teście, więc nie ma jak sprawdzić
 * granicy 120 minut ani tego, że przypomniana rezerwacja nie dostanie drugiego maila.
 * Każda zmiana reguły to zmiana "na ślepo". Test sceny dla start tylko dokumentuje,
 * że run() wybucha na konstruktorze bazy.
 */
public final class ShowtimeReminderJob {
    public int run() {
        LegacyDatabase database = new LegacyDatabase(); // ukryta zależność 1: połączenie z produkcją
        LocalDateTime now = LocalDateTime.now(); // ukryta zależność 2: zegar systemowy
        int sent = 0;
        for (PaidBooking booking : database.paidBookings()) {
            long minutes = Duration.between(now, booking.start()).toMinutes();
            if (!booking.reminded() && minutes > 0 && minutes <= 120) {
                ReminderMailer.send(booking.email(), // ukryta zależność 3: statyczny SMTP
                        "Przypomnienie: " + booking.title(),
                        "Seans zaczyna sie o " + booking.start().toLocalTime());
                database.markReminded(booking.id());
                sent++;
            }
        }
        return sent;
    }
}
