namespace Training.Workshop.M9.S06ModularMonolith.Step1.Sales;

/// <summary>Dostęp do tabeli rezerwacji we wspólnej bazie LegacyDb.</summary>
public sealed class BookingRepository
{
    public string NextId()
    {
        return "B" + (LegacyDb.Sequence++);
    }

    public void Save(Booking booking)
    {
        LegacyDb.Bookings[booking.Id] = booking;
    }

    /// <summary>Zwraca null, gdy rezerwacji nie ma - jak LegacyDb.Bookings.TryGetValue(); inny kontrakt to osobna zmiana.</summary>
    public Booking? Find(string id)
    {
        return LegacyDb.Bookings.GetValueOrDefault(id);
    }

    public IReadOnlyCollection<Booking> All()
    {
        return LegacyDb.Bookings.Values;
    }
}
