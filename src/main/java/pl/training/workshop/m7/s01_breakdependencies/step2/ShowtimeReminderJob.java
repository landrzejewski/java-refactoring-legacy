package pl.training.workshop.m7.s01_breakdependencies.step2;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.Supplier;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/**
 * Krok 2: Parameterize Constructor z java.time.Clock - czas przestaje być ukrytym wejściem.
 *
 * Co się zmieniło: konstruktor dostaje Clock, a run() czyta LocalDateTime.now(clock).
 * Domyślny konstruktor podaje Clock.systemDefaultZone(), czyli ten sam zegar co LocalDateTime.now().
 * Zegar czytamy w tym samym miejscu co wcześniej (raz, na początku run()).
 *
 * Co to daje: test ustawia stały zegar i sprawdza granice 120 i 121 minut.
 * Czego nadal nie ma: obserwacji maili. Gdy jakaś rezerwacja się kwalifikuje, run()
 * woła statyczny ReminderMailer i test widzi tylko wyjątek SMTP. Na następny krok zostaje mailer.
 */
public final class ShowtimeReminderJob {
    private final Supplier<BookingStore> stores;
    private final Clock clock;

    public ShowtimeReminderJob() {
        this(LegacyDatabase::new, Clock.systemDefaultZone());
    }

    public ShowtimeReminderJob(Supplier<BookingStore> stores, Clock clock) {
        this.stores = Objects.requireNonNull(stores, "stores");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public int run() {
        BookingStore database = stores.get(); // nowe połączenie przy każdym run(), jak w start
        LocalDateTime now = LocalDateTime.now(clock); // czas z wstrzykniętego zegara, czytany raz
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
