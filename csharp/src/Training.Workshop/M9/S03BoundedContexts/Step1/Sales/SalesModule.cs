using Training.Workshop.M9.S03BoundedContexts.Step1.Model;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step1.Sales;

public sealed class SalesModule
{
    public string TicketPrice(string screeningId, int row)
    {
        return Priced(new Screening(ScreeningTable.Find(screeningId))).PriceFor(row).ToString();
    }

    /// <summary>Tłumaczenie wspólnego modelu na model sprzedaży.</summary>
    private static PricedScreening Priced(Screening screening)
    {
        var basePrice = screening.Format switch
        {
            "2D" => Money.Of("25.00"),
            "3D" => Money.Of("32.00"),
            _ => Money.Of("40.00"),
        };
        return new PricedScreening(basePrice, screening.VipFromRow,
            screening.IsSpecial ? Money.Of("5.00") : Money.Zero);
    }
}
