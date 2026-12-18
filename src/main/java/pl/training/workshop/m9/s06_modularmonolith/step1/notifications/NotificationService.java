package pl.training.workshop.m9.s06_modularmonolith.step1.notifications;

// powiadomienia zależą od sprzedaży tylko przez format kwot, a sprzedaż od powiadomień: cykl
import pl.training.workshop.m9.s06_modularmonolith.step1.sales.Formats;

/**
 * Krok 1: przeniesione do modułu powiadomień bez zmian. Import {@code sales.Formats} zamyka cykl
 * z modułem sprzedaży, który woła tę klasę.
 */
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
