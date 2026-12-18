package pl.training.workshop.m7.s01_breakdependencies.step2;

import java.util.List;

import pl.training.workshop.m7.s01_breakdependencies.PaidBooking;

/**
 * Najwęższy kontrakt, którego potrzebuje ShowtimeReminderJob: dwie metody wydzielone
 * z LegacyDatabase (Extract Interface, powstaje w kroku 1).
 *
 * Interfejs ma tylko to, czego używa zadanie. Interfejs "na zapas" ze wszystkimi metodami bazy
 * utrudniłby pisanie fake w teście i zmieniałby się przy każdej zmianie LegacyDatabase.
 */
public interface BookingStore {
    List<PaidBooking> paidBookings();

    void markReminded(String bookingId);
}
