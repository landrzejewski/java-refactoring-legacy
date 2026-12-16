using Training.Workshop.M9.S05DomainEvents.Start.Loyalty;
using Training.Workshop.M9.S05DomainEvents.Start.Notifications;

namespace Training.Workshop.M9.S05DomainEvents.Start.Sales;

/// <summary>Sprzedaż zna każdy moduł, który chce wiedzieć o płatności, i czeka, aż wszystkie skończą pracę.</summary>
public sealed class SalesModule
{
    private readonly Dictionary<string, Booking> _bookings = new();
    private readonly List<string> _cardCharges = [];
    private readonly LoyaltyModule _loyalty;
    private readonly NotificationsModule _notifications;

    public SalesModule(LoyaltyModule loyalty, NotificationsModule notifications)
    {
        _loyalty = loyalty;
        _notifications = notifications;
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
        _loyalty.AwardFor(bookingId);
        _notifications.TicketsPaid(booking.Email, booking.Id);
        booking.Status = "PAID";
        return "PAID " + booking.Amount;
    }

    public string Status(string bookingId) => _bookings[bookingId].Status;

    /// <summary>Potrzebne programowi lojalnościowemu: stąd zależność w obie strony.</summary>
    public string EmailOf(string bookingId) => _bookings[bookingId].Email;

    public int AmountOf(string bookingId) => _bookings[bookingId].Amount;

    public IReadOnlyList<string> CardCharges() => _cardCharges.ToList();
}
