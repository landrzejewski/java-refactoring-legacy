namespace Training.Workshop.M9.S05DomainEvents.Step2.Sales;

/// <summary>Sprzedaż kończy swoją pracę sama: obciąża kartę, zmienia status i zapisuje zdarzenie do wysłania.</summary>
public sealed class SalesModule
{
    private readonly Dictionary<string, Booking> _bookings = new();
    private readonly List<string> _cardCharges = [];
    private readonly Outbox _outbox;

    public SalesModule(Outbox outbox)
    {
        _outbox = outbox;
    }

    public string Book(string email, int amount)
    {
        var id = "B" + (_bookings.Count + 1);
        _bookings[id] = new Booking(id, email, amount);
        return id;
    }

    public string Pay(string bookingId)
    {
        var booking = _bookings[bookingId];
        if (booking.Status != "NEW")
        {
            return "ERROR: " + booking.Status;
        }
        _cardCharges.Add(booking.Id + " " + booking.Amount);
        // te dwa zapisy to jedna transakcja w bazie
        booking.Status = "PAID";
        _outbox.Add(new TicketsPaid(booking.Id, booking.Email, booking.Amount));
        return "PAID " + booking.Amount;
    }

    public string Status(string bookingId) => _bookings[bookingId].Status;

    public IReadOnlyList<string> CardCharges() => _cardCharges.ToList();
}
