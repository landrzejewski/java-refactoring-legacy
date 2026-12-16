using Training.Workshop.M9.S06ModularMonolith.Step2.Loyalty;
using Training.Workshop.M9.S06ModularMonolith.Step2.Notifications;
using Training.Workshop.M9.S06ModularMonolith.Step2.Payments;
using Training.Workshop.M9.S06ModularMonolith.Step2.Repertoire;

namespace Training.Workshop.M9.S06ModularMonolith.Step2.Sales;

/// <summary>Sprzedaż: rezerwacje i ich cykl życia. O miejsca prosi repertuar, o punkty program lojalnościowy.</summary>
public sealed class BookingService
{
    private readonly PricingService _pricing = new();
    private readonly BookingRepository _bookings = new();
    private readonly Screenings _screenings;
    private readonly LoyaltyModule _loyalty;
    private readonly NotificationService _notifications;
    private readonly Func<DateTime> _clock;

    public BookingService(Screenings screenings, LoyaltyModule loyalty, NotificationService notifications,
        Func<DateTime> clock)
    {
        _screenings = screenings;
        _loyalty = loyalty;
        _notifications = notifications;
        _clock = clock;
    }

    public string Book(string screeningId, string email, string? phone,
        string[]? seats, string[]? types, bool web, bool ownGlasses)
    {
        Screening? screening = _screenings.Find(screeningId);
        if (screening == null)
        {
            return "ERROR: no screening " + screeningId;
        }
        if (seats == null || seats.Length == 0)
        {
            return "ERROR: no seats";
        }
        if (types == null || types.Length != seats.Length)
        {
            return "ERROR: types do not match seats";
        }
        string? refusal = screening.Refusal(seats);
        if (refusal != null)
        {
            return "ERROR: " + refusal;
        }
        double sum = _pricing.TicketsSum(screening.Format, screening.Start, screening.VipFromRow,
            seats, types, ownGlasses);
        double total = sum + _pricing.BookingFee(web, seats.Length);
        string id = _bookings.NextId();
        screening.Take(seats);
        _bookings.Save(new Booking(id, screeningId, email, phone, seats, types, web,
            total, _clock(), sum));
        _notifications.BookingCreated(email, id, screening.Title, seats, total);
        return id;
    }

    public string Pay(string bookingId, string? card)
    {
        var b = _bookings.Find(bookingId);
        if (b == null)
        {
            return "ERROR: no booking";
        }
        int status = b.Status;
        if (status == 1)
        {
            return "ERROR: already paid";
        }
        else if (status == 2)
        {
            return "ERROR: already used";
        }
        else if (status == 3)
        {
            return "ERROR: expired";
        }
        else if (status == 4)
        {
            return "ERROR: cancelled";
        }
        if (!LegacyPaymentGateway.Charge(card, b.Total))
        {
            _notifications.PaymentDeclined(b.Email, bookingId);
            return "ERROR: payment declined";
        }
        b.MarkPaid(card);
        _loyalty.Award(b.Email, b.TicketsSum);
        _notifications.TicketsPaid(b.Email, b.Phone, bookingId, b.Total, _loyalty.PointsFor(b.TicketsSum));
        return "OK";
    }

    public string Cancel(string bookingId)
    {
        var b = _bookings.Find(bookingId);
        if (b == null)
        {
            return "ERROR: no booking";
        }
        int status = b.Status;
        if (status == 2 || status == 3 || status == 4)
        {
            return "ERROR: cannot cancel";
        }
        Screening screening = _screenings.Get(b.ScreeningId);
        screening.Release(b.Seats);
        b.Status = 4;
        double refund = 0;
        if (status == 1)
        {
            DateTime now = _clock();
            DateTime start = screening.Start;
            double tickets = b.TicketsSum;
            if (now >= start)
            {
                refund = 0;
            }
            else if ((long)(start - now).TotalHours >= 24)
            {
                refund = tickets;
            }
            else
            {
                refund = tickets * 0.5;
            }
            refund = refund - 3.00;
            if (refund < 0)
            {
                refund = 0;
            }
            refund = Math.Floor(refund * 100 + 0.5) / 100.0;
            if (refund > 0)
            {
                LegacyPaymentGateway.Refund(b.Card, refund);
            }
            _loyalty.TakeBack(b.Email, tickets);
        }
        _notifications.BookingCancelled(b.Email, bookingId, refund);
        return "REFUND " + Formats.Amount(refund);
    }

    public void ExpireOld()
    {
        DateTime now = _clock();
        foreach (var b in _bookings.All())
        {
            if (b.Status == 0
                && (long)(now - b.CreatedAt).TotalMinutes >= 15)
            {
                b.Status = 3;
                _screenings.Get(b.ScreeningId).Release(b.Seats);
                _notifications.BookingExpired(b.Email, b.Id);
            }
        }
    }

    public string Use(string bookingId)
    {
        var b = _bookings.Find(bookingId);
        if (b == null)
        {
            return "ERROR: no booking";
        }
        if (b.Status != 1)
        {
            return "ERROR: not paid";
        }
        b.Status = 2;
        return "OK";
    }

    /// <summary>Odczyt dla raportów: tylko rezerwacje opłacone i wykorzystane, w kolejności powstania.</summary>
    public IReadOnlyList<SoldTickets> SoldTickets()
    {
        return _bookings.All()
            .Where(b => b.Status == 1 || b.Status == 2)
            .Select(b => new SoldTickets(b.ScreeningId, b.Seats.Length, b.TicketsSum, b.Total))
            .ToList();
    }
}
