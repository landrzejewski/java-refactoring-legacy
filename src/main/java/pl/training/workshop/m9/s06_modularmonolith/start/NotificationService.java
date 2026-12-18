package pl.training.workshop.m9.s06_modularmonolith.start;

/**
 * Treść powiadomień i statyczny {@code LegacyMailer}, wydzielone w m7/s13. Fasada woła tu jedną metodę
 * na każdy fakt biznesowy.
 */
final class NotificationService {
    void bookingCreated(String email, String bookingId, String title, String[] seats, double total) {
        LegacyMailer.send(email, "Rezerwacja " + bookingId,
                "Film: " + title + ", miejsca: " + String.join(",", seats)
                        + ", do zaplaty: " + Formats.amount(total));
    }

    void paymentDeclined(String email, String bookingId) {
        LegacyMailer.send(email, "Platnosc odrzucona", "Rezerwacja " + bookingId);
    }

    void ticketsPaid(String email, String phone, String bookingId, double paid, int points) {
        LegacyMailer.send(email, "Bilety " + bookingId, "Oplacono " + Formats.amount(paid)
                + ", punkty: +" + points);
        if (phone != null) {
            LegacyMailer.sms(phone, "CineLegacy: bilety " + bookingId + " oplacone");
        }
    }

    void bookingExpired(String email, String bookingId) {
        LegacyMailer.send(email, "Rezerwacja wygasla", bookingId);
    }

    void bookingCancelled(String email, String bookingId, double refund) {
        LegacyMailer.send(email, "Anulowano " + bookingId, "Zwrot: " + Formats.amount(refund));
    }
}
