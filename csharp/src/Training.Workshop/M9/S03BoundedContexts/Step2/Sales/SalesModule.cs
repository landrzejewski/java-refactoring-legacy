using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step2.Sales;

public sealed class SalesModule
{
    public string TicketPrice(string screeningId, int row)
    {
        return Priced(ScreeningTable.Find(screeningId)).PriceFor(row).ToString();
    }

    /// <summary>Tłumaczenie wiersza na model sprzedaży.</summary>
    private static PricedScreening Priced(ScreeningRow row)
    {
        var basePrice = row.Format switch
        {
            "2D" => Money.Of("25.00"),
            "3D" => Money.Of("32.00"),
            _ => Money.Of("40.00"),
        };
        return new PricedScreening(basePrice, row.VipFromRow, row.Special ? Money.Of("5.00") : Money.Zero);
    }
}
