namespace Training.Workshop.M9.S03BoundedContexts.Step1.Model;

/// <summary>Wspólny model bez reguł: cena i stawka dystrybutora mieszkają już w modułach, które ich używają.</summary>
public sealed class Screening
{
    private readonly ScreeningRow _row;

    public Screening(ScreeningRow row)
    {
        _row = row;
    }

    public string Title => _row.Title;

    public string? OriginalTitle => _row.OriginalTitle;

    public string Hall => _row.Hall;

    public string Format => _row.Format;

    public int VipFromRow => _row.VipFromRow;

    public string Distributor => _row.Distributor;

    public int Week => _row.Week;

    /// <summary>Repertuar: pokaz z gościem. Sprzedaż: dopłata 5 zł. Rozliczenia: stała stawka 50%.</summary>
    public bool IsSpecial => _row.Special;
}
