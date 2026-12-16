using Training.Workshop.M9.S05DomainEvents.Step1.Events;

namespace Training.Workshop.M9.S05DomainEvents.Step1.Sales;

/// <summary>Sprzedaż ogłasza, że bilety opłacono. Nie wie, kto tego słucha.</summary>
public sealed class SalesModule
{
    private readonly Dictionary<string, Booking> _bookings = new();
    private readonly List<string> _cardCharges = [];
    private readonly EventBus<TicketsPaid> _events;

    public SalesModule(EventBus<TicketsPaid> events)
    {
        _events = events;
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
        _events.Publish(new TicketsPaid(booking.Id, booking.Email, booking.Amount));
        booking.Status = "PAID";
        return "PAID " + booking.Amount;
    }

    public string Status(string bookingId) => _bookings[bookingId].Status;

    public IReadOnlyList<string> CardCharges() => _cardCharges.ToList();
}
