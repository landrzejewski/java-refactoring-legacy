namespace Training.Workshop.M9.S04Aggregate.Step2;

/// <summary>Jak baza danych: Find oddaje kopię, a Save zapisuje cały agregat. Wygrywa ostatni zapis.</summary>
public sealed class ScreeningRepository
{
    private static readonly IReadOnlyDictionary<string, string> Empty = new Dictionary<string, string>();

    private readonly Dictionary<string, IReadOnlyDictionary<string, string>> _rows = new();

    public Screening Find(string id) => new(id, _rows.GetValueOrDefault(id, Empty));

    public void Save(Screening screening) => _rows[screening.Id] = screening.CustomerBySeat();
}
