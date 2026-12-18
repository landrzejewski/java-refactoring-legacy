package pl.training.workshop.m7.s01_breakdependencies.step3;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.Supplier;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/**
 * Krok 3: Subclass and Override Method (Feathers; wariant Extract and Override Call).
 *
 * Co się zmieniło: jedno kłopotliwe wywołanie ReminderMailer.send(...) przenieśliśmy
 * do chronionej metody sendReminder() (Extract Method), a z klasy zdjęliśmy final.
 * Test tworzy anonimową podklasę, nadpisuje sendReminder() i zapisuje wiadomości do listy.
 * To pierwszy prawdziwy test tej klasy: widzi wysłane maile i oznaczone rezerwacje.
 *
 * Dlaczego tak, a nie od razu trzeci parametr konstruktora: to najmniejszy możliwy ruch
 * bez testu, robiony automatyczną refaktoryzacją IDE. Gdy konstruktora nie można jeszcze
 * bezpiecznie zmienić (np. ma wielu klientów), ten seam bywa jedynym tanim wyjściem.
 *
 * Koszt: klasa otwarta do dziedziczenia tylko dla testu, a test zależy od nazwy metody chronionej.
 * Ten seam jest tymczasowy i krok 4 go usuwa.
 */
public class ShowtimeReminderJob {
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
                sendReminder(booking.email(), // seam: test nadpisuje tę metodę w podklasie
                        "Przypomnienie: " + booking.title(),
                        "Seans zaczyna sie o " + booking.start().toLocalTime());
                database.markReminded(booking.id());
                sent++;
            }
        }
        return sent;
    }

    /** Seam dla testu: podklasa nadpisuje tę metodę. W produkcji woła statyczny mailer jak w start. */
    protected void sendReminder(String to, String subject, String body) {
        ReminderMailer.send(to, subject, body);
    }
}
