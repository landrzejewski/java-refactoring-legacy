namespace Training.Workshop.M9.S04Aggregate.Start;

/// <summary>Worek na dane: oddaje swoje żywe kolekcje, więc reguł o miejscach musi pilnować każdy, kto go używa.</summary>
public sealed class Screening
{
    public int Rows => 3;

    public int SeatsPerRow => 4;

    public SortedSet<string> Taken { get; } = new(StringComparer.Ordinal);

    public List<Reservation> Reservations { get; } = [];
}
