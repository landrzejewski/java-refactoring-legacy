namespace Training.Workshop.M9.S06ModularMonolith.Start;

/// <summary>Dostęp do tabeli rezerwacji we wspólnej bazie LegacyDb.</summary>
internal sealed class BookingRepository
{
    internal string NextId()
    {
        return "B" + (LegacyDb.Sequence++);
    }

    internal void Save(Booking booking)
    {
        LegacyDb.Bookings[booking.Id] = booking;
    }

    /// <summary>Zwraca null, gdy rezerwacji nie ma - jak LegacyDb.Bookings.TryGetValue(); inny kontrakt to osobna zmiana.</summary>
    internal Booking? Find(string id)
    {
        return LegacyDb.Bookings.GetValueOrDefault(id);
    }

    internal IReadOnlyCollection<Booking> All()
    {
        return LegacyDb.Bookings.Values;
    }
}
