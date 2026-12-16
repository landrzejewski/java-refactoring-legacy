namespace Training.Workshop.M9.S04Aggregate.Step1;

public sealed record Reservation(string Id, Screening Screening, string Customer, IReadOnlyList<string> Seats);
