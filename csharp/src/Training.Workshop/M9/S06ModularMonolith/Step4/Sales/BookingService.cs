using Training.Workshop.M9.S06ModularMonolith.Step4.Payments;
using Training.Workshop.M9.S06ModularMonolith.Step4.Repertoire;
using Training.Workshop.M9.S06ModularMonolith.Step4.Sales.Internal;
using Training.Workshop.M9.S06ModularMonolith.Step4.Shared;

namespace Training.Workshop.M9.S06ModularMonolith.Step4.Sales;

/// <summary>Sprzedaż: rezerwacje i ich cykl życia. Ogłasza zdarzenia i nie wie, kto ich słucha.</summary>
public sealed class BookingService
{
    private readonly PricingService _pricing = new();
    private readonly BookingRepository _bookings = new();
    private readonly Screenings _screenings;
    private readonly Action<SalesEvent> _events;
    private readonly Func<DateTime> _clock;

    public BookingService(Screenings screenings, Action<SalesEvent> events, Func<DateTime> clock)
    {
        _screenings = screenings;
        _events = events;
        _clock = clock;
    }

    public string Book(string screeningId, string email, string? phone,
        string[]? seats, string[]? types, bool web, bool ownGlasses)
    {
        ScreeningInfo? screening = _screenings.Find(screeningId);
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
        string? refusal = _screenings.Refusal(screeningId, seats);
        if (refusal != null)
        {
            return "ERROR: " + refusal;
        }
        double sum = _pricing.TicketsSum(screening.Format, screening.Start, screening.VipFromRow,
            seats, types, ownGlasses);
        double total = sum + _pricing.BookingFee(web, seats.Length);
        string id = _bookings.NextId();
        _screenings.TakeSeats(screeningId, seats);
        _bookings.Save(new Booking(id, screeningId, email, phone, seats, types, web,
            total, _clock(), sum));
        _events(new SalesEvent.BookingCreated(id, email, screening.Title, seats, total));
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
            _events(new SalesEvent.PaymentDeclined(bookingId, b.Email));
            return "ERROR: payment declined";
        }
        b.MarkPaid(card);
        _events(new SalesEvent.TicketsPaid(bookingId, b.Email, b.Phone, b.Total, b.TicketsSum));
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
        _screenings.ReleaseSeats(b.ScreeningId, b.Seats);
        b.Status = 4;
        double refund = 0;
        if (status == 1)
        {
            DateTime now = _clock();
            DateTime start = _screenings.Get(b.ScreeningId).Start;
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
        }
        _events(new SalesEvent.BookingCancelled(bookingId, b.Email, refund, status == 1 ? b.TicketsSum : 0));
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
                _screenings.ReleaseSeats(b.ScreeningId, b.Seats);
                _events(new SalesEvent.BookingExpired(b.Id, b.Email));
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
