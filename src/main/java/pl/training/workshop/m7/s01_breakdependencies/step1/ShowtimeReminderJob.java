package pl.training.workshop.m7.s01_breakdependencies.step1;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.Supplier;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/**
 * Krok 1: Extract Interface + Parameterize Constructor (Feathers) dla bazy danych.
 *
 * Co się zmieniło: z LegacyDatabase wydzieliliśmy interfejs BookingStore, a klasa dostaje
 * z zewnątrz {@code Supplier<BookingStore>}, czyli fabrykę bazy. Konstruktor bezargumentowy
 * przekazuje LegacyDatabase::new, więc produkcja składa to samo co wcześniej.
 *
 * Dlaczego fabryka, a nie gotowa baza: start otwierał połączenie przy każdym run().
 * Gdyby domyślny konstruktor robił this(new LegacyDatabase()), połączenie powstawałoby
 * przy tworzeniu zadania, a wyjątek poleciałby z konstruktora zamiast z run().
 * To byłaby zmiana czasu życia i momentu błędu (pilnuje tego test step1KeepsConnectionLifetime...).
 *
 * Bez zmian: reguła przypomnień, zegar systemowy i statyczny mailer. Test może już podać
 * fałszywą bazę, ale tylko dla przypadków, w których żaden mail nie wychodzi.
 * Na następny krok zostaje czas.
 */
public final class ShowtimeReminderJob {
    private final Supplier<BookingStore> stores;

    public ShowtimeReminderJob() {
        this(LegacyDatabase::new);
    }

    public ShowtimeReminderJob(Supplier<BookingStore> stores) {
        this.stores = Objects.requireNonNull(stores, "stores");
    }

    public int run() {
        BookingStore database = stores.get(); // nowe połączenie przy każdym run(), jak w start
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
