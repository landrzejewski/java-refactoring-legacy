namespace Training.Workshop.M9.S04Aggregate.Step3;

/// <summary>
/// Optymistyczna blokada: wiersz ma numer wersji, a Save udaje się tylko wtedy, gdy wersja
/// nie zmieniła się od odczytu (w SQL: UPDATE ... WHERE id = ? AND version = ?).
/// </summary>
public sealed class ScreeningRepository
{
    private sealed record Row(IReadOnlyDictionary<string, string> CustomerBySeat, int Version);

    private static readonly Row Empty = new(new Dictionary<string, string>(), 0);

    private readonly Dictionary<string, Row> _rows = new();

    public Screening Find(string id)
    {
        var row = _rows.GetValueOrDefault(id, Empty);
        return new Screening(id, row.CustomerBySeat, row.Version);
    }

    public void Save(Screening screening)
    {
        int current = _rows.GetValueOrDefault(screening.Id, Empty).Version;
        if (current != screening.Version)
        {
            throw new ConcurrentChangeException(screening.Id);
        }
        _rows[screening.Id] = new Row(screening.CustomerBySeat(), current + 1);
    }
}
