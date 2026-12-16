using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Start.Model;

/// <summary>
/// Jeden wspólny model seansu dla całej firmy. Każdy dział dołożył tu swoje pola i metody,
/// a słowo "special" znaczy co innego dla repertuaru, sprzedaży i rozliczeń.
/// </summary>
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

    public string Distributor => _row.Distributor;

    /// <summary>Repertuar: pokaz z gościem. Sprzedaż: dopłata 5 zł. Rozliczenia: stała stawka 50%.</summary>
    public bool IsSpecial => _row.Special;

    public Money Price(int seatRow)
    {
        var price = _row.Format switch
        {
            "2D" => Money.Of("25.00"),
            "3D" => Money.Of("32.00"),
            _ => Money.Of("40.00"),
        };
        if (seatRow >= _row.VipFromRow)
        {
            price = price.Plus(Money.Of("10.00"));
        }
        return IsSpecial ? price.Plus(Money.Of("5.00")) : price;
    }

    public int DistributorPercent()
    {
        if (IsSpecial || _row.Week == 1)
        {
            return 50;
        }
        return _row.Week == 2 ? 40 : 35;
    }
}
