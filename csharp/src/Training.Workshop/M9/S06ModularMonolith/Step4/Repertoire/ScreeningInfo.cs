namespace Training.Workshop.M9.S06ModularMonolith.Step4.Repertoire;

/// <summary>Opublikowany opis seansu. Tylko do odczytu: miejsca zmienia wyłącznie moduł repertuaru.</summary>
public sealed record ScreeningInfo(string Title, int Format, DateTime Start, int VipFromRow);
