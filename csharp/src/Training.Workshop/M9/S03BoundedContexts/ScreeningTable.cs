namespace Training.Workshop.M9.S03BoundedContexts;

/// <summary>Wspólna baza sceny (stabilna).</summary>
public static class ScreeningTable
{
    private static readonly IReadOnlyDictionary<string, ScreeningRow> Rows = new[]
    {
        new ScreeningRow("S1", "Diuna", "Dune", "Sala 1", "IMAX", 10, "Warner", 1, false),
        new ScreeningRow("S2", "Kraina Lodu", "Frozen", "Sala 2", "3D", 7, "Disney", 2, true),
        new ScreeningRow("S3", "Amator", null, "Sala 3", "2D", 9, "Filmoteka", 6, false),
    }.ToDictionary(row => row.Id);

    public static ScreeningRow Find(string id)
    {
        return Rows.GetValueOrDefault(id) ?? throw new ArgumentException("no screening " + id);
    }
}
