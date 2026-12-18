package pl.training.workshop.m9.s06_modularmonolith.step2.notifications;

import pl.training.workshop.m9.s06_modularmonolith.step2.sales.Formats;

/** Krok 2: bez zmian. Cykl ze sprzedażą przez {@code sales.Formats} nadal istnieje. */
public final class NotificationService {
    public void bookingCreated(String email, String bookingId, String title, String[] seats, double total) {
        LegacyMailer.send(email, "Rezerwacja " + bookingId,
                "Film: " + title + ", miejsca: " + String.join(",", seats)
                        + ", do zaplaty: " + Formats.amount(total));
    }

    public void paymentDeclined(String email, String bookingId) {
        LegacyMailer.send(email, "Platnosc odrzucona", "Rezerwacja " + bookingId);
    }

    public void ticketsPaid(String email, String phone, String bookingId, double paid, int points) {
        LegacyMailer.send(email, "Bilety " + bookingId, "Oplacono " + Formats.amount(paid)
                + ", punkty: +" + points);
        if (phone != null) {
            LegacyMailer.sms(phone, "CineLegacy: bilety " + bookingId + " oplacone");
        }
    }

    public void bookingExpired(String email, String bookingId) {
        LegacyMailer.send(email, "Rezerwacja wygasla", bookingId);
    }

    public void bookingCancelled(String email, String bookingId, double refund) {
        LegacyMailer.send(email, "Anulowano " + bookingId, "Zwrot: " + Formats.amount(refund));
    }
}
