namespace Training.Workshop.M9.S04Aggregate.Start;

/// <summary>Rezerwacja trzyma cały obiekt seansu, a seans listę rezerwacji: jeden wielki graf obiektów.</summary>
public sealed record Reservation(string Id, Screening Screening, string Customer, IReadOnlyList<string> Seats);
