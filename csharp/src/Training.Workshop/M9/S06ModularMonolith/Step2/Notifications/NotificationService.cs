using Training.Workshop.M9.S06ModularMonolith.Step2.Sales;

namespace Training.Workshop.M9.S06ModularMonolith.Step2.Notifications;

/// <summary>Treść powiadomień i statyczny LegacyMailer.</summary>
public sealed class NotificationService
{
    public void BookingCreated(string email, string bookingId, string title, string[] seats, double total)
    {
        LegacyMailer.Send(email, "Rezerwacja " + bookingId,
            "Film: " + title + ", miejsca: " + string.Join(",", seats)
            + ", do zaplaty: " + Formats.Amount(total));
    }

    public void PaymentDeclined(string email, string bookingId)
    {
        LegacyMailer.Send(email, "Platnosc odrzucona", "Rezerwacja " + bookingId);
    }

    public void TicketsPaid(string email, string? phone, string bookingId, double paid, int points)
    {
        LegacyMailer.Send(email, "Bilety " + bookingId, "Oplacono " + Formats.Amount(paid)
            + ", punkty: +" + points);
        if (phone != null)
        {
            LegacyMailer.Sms(phone, "CineLegacy: bilety " + bookingId + " oplacone");
        }
    }

    public void BookingExpired(string email, string bookingId)
    {
        LegacyMailer.Send(email, "Rezerwacja wygasla", bookingId);
    }

    public void BookingCancelled(string email, string bookingId, double refund)
    {
        LegacyMailer.Send(email, "Anulowano " + bookingId, "Zwrot: " + Formats.Amount(refund));
    }
}
