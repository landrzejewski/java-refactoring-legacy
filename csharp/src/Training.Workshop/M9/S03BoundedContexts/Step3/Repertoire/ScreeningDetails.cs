namespace Training.Workshop.M9.S03BoundedContexts.Step3.Repertoire;

/// <summary>
/// Język opublikowany repertuaru: stabilny kontrakt dla innych modułów. Wieloznaczne "special"
/// ma tu nazwę, która mówi, co naprawdę się wydarzy.
/// </summary>
public sealed record ScreeningDetails(string Title, string? OriginalTitle, string Format, int VipFromRow,
    string Distributor, int Week, bool GuestVisit);
