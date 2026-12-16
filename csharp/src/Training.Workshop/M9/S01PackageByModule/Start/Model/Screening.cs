using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Start.Model;

public sealed record Screening(string Id, string Title, Money Price, int FreeSeats);
