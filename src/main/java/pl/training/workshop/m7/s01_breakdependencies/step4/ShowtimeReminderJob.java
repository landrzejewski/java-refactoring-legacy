package pl.training.workshop.m7.s01_breakdependencies.step4;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.Supplier;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/**
 * Krok 4 (rozwiązanie): seam z dziedziczenia zamieniony na zależność konstruktora.
 *
 * Co się zmieniło: zamiast metody chronionej klasa dostaje ReminderSender (interfejs
 * funkcyjny), a test podaje lambdę. Klasa znów jest final. Zmianę robimy pod ochroną
 * testu z kroku 3, który przechodzi dla obu wariantów (podklasa i lambda).
 *
 * Bez zmian: domyślny konstruktor składa LegacyDatabase::new, zegar systemowy
 * i ReminderMailer::send, więc produkcja działa jak w start. Reguła przypomnień
 * nie zmieniła się ani o znak. Zmieniło się tylko miejsce, w którym zapada decyzja,
 * której implementacji użyć (punkt aktywacji seamu to konstruktor).
 *
 * Koszt: trzy nowe małe typy i konstruktor z trzema parametrami. W zamian klasa ma test
 * z granicą 120/121 minut i można bezpiecznie dodać nową regułę, np. przypomnienie SMS.
 */
public final class ShowtimeReminderJob {
    private final Supplier<BookingStore> stores;
    private final Clock clock;
    private final ReminderSender sender;

    public ShowtimeReminderJob() {
        this(LegacyDatabase::new, Clock.systemDefaultZone(), ReminderMailer::send);
    }

    public ShowtimeReminderJob(Supplier<BookingStore> stores, Clock clock, ReminderSender sender) {
        this.stores = Objects.requireNonNull(stores, "stores");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.sender = Objects.requireNonNull(sender, "sender");
    }

    public int run() {
        BookingStore database = stores.get(); // nowe połączenie przy każdym run(), jak w start
        LocalDateTime now = LocalDateTime.now(clock); // czas z wstrzykniętego zegara, czytany raz
        int sent = 0;
        for (PaidBooking booking : database.paidBookings()) {
            long minutes = Duration.between(now, booking.start()).toMinutes();
            if (!booking.reminded() && minutes > 0 && minutes <= 120) {
                sender.send(booking.email(), // seam: implementację wybiera konstruktor
                        "Przypomnienie: " + booking.title(),
                        "Seans zaczyna sie o " + booking.start().toLocalTime());
                database.markReminded(booking.id());
                sent++;
            }
        }
        return sent;
    }
}
