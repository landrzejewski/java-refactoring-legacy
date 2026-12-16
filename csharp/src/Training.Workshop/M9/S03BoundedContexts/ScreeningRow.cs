namespace Training.Workshop.M9.S03BoundedContexts;

/// <summary>Wiersz jednej, szerokiej tabeli screenings (stabilny): kolumny dokładane latami przez trzy działy.</summary>
public sealed record ScreeningRow(string Id, string Title, string? OriginalTitle, string Hall, string Format,
    int VipFromRow, string Distributor, int Week, bool Special);
