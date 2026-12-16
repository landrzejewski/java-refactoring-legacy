namespace Training.Workshop.M9.S04Aggregate.Step3;

/// <summary>Osobny agregat. O seansie wie tylko tyle, jaki ma identyfikator.</summary>
public sealed record Reservation(string Id, string ScreeningId, string Customer, IReadOnlyList<string> Seats);
