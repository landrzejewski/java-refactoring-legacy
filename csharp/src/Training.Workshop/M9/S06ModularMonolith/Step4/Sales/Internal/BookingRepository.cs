namespace Training.Workshop.M9.S06ModularMonolith.Step4.Sales.Internal;

/// <summary>Właściciel danych o rezerwacjach.</summary>
internal sealed class BookingRepository
{
    private readonly Dictionary<string, Booking> _bookings = new();
    private int _sequence = 1;

    internal string NextId()
    {
        return "B" + _sequence++;
    }

    internal void Save(Booking booking)
    {
        _bookings[booking.Id] = booking;
    }

    /// <summary>Rezerwacja albo null, gdy jej nie ma.</summary>
    internal Booking? Find(string id)
    {
        return _bookings.GetValueOrDefault(id);
    }

    internal IReadOnlyCollection<Booking> All()
    {
        return _bookings.Values;
    }
}
