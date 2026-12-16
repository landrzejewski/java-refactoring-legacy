using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Step2.Repertoire;

/// <summary>To, co repertuar mówi innym modułom o seansie. Wewnętrzny Screening może się zmieniać niezależnie.</summary>
public sealed record ScreeningOffer(string Title, Money Price, int FreeSeats);
