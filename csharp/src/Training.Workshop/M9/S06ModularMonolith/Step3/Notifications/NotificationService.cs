using System.Diagnostics;
using Training.Workshop.M9.S06ModularMonolith.Step3.Loyalty;
using Training.Workshop.M9.S06ModularMonolith.Step3.Sales;
using Training.Workshop.M9.S06ModularMonolith.Step3.Shared;

namespace Training.Workshop.M9.S06ModularMonolith.Step3.Notifications;

/// <summary>Zamienia zdarzenia sprzedaży na maile i SMS-y. Liczbę punktów do treści maila podaje program lojalnościowy.</summary>
public sealed class NotificationService
{
    private readonly LoyaltyModule _loyalty;

    public NotificationService(LoyaltyModule loyalty)
    {
        _loyalty = loyalty;
    }

    public void On(SalesEvent @event)
    {
        switch (@event)
        {
            case SalesEvent.BookingCreated created:
                LegacyMailer.Send(created.Email, "Rezerwacja " + created.BookingId,
                    "Film: " + created.Title + ", miejsca: " + string.Join(",", created.Seats)
                    + ", do zaplaty: " + Formats.Amount(created.Total));
                break;
            case SalesEvent.PaymentDeclined declined:
                LegacyMailer.Send(declined.Email, "Platnosc odrzucona", "Rezerwacja " + declined.BookingId);
                break;
            case SalesEvent.TicketsPaid paid:
                TicketsPaid(paid);
                break;
            case SalesEvent.BookingExpired expired:
                LegacyMailer.Send(expired.Email, "Rezerwacja wygasla", expired.BookingId);
                break;
            case SalesEvent.BookingCancelled cancelled:
                LegacyMailer.Send(cancelled.Email, "Anulowano " + cancelled.BookingId,
                    "Zwrot: " + Formats.Amount(cancelled.Refund));
                break;
            default:
                // w Javie kompletność switcha sprawdza kompilator, w C# nowe zdarzenie wykryje dopiero wykonanie
                throw new UnreachableException("unknown event: " + @event);
        }
    }

    private void TicketsPaid(SalesEvent.TicketsPaid paid)
    {
        LegacyMailer.Send(paid.Email, "Bilety " + paid.BookingId, "Oplacono " + Formats.Amount(paid.Total)
            + ", punkty: +" + _loyalty.PointsFor(paid.TicketsSum));
        if (paid.Phone != null)
        {
            LegacyMailer.Sms(paid.Phone, "CineLegacy: bilety " + paid.BookingId + " oplacone");
        }
    }
}
