using Training.Workshop.M9.S03BoundedContexts.Step3.Repertoire;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step3.Sales;

/// <summary>Warstwa antykorupcyjna sprzedaży: jedyne miejsce, które zna kształt danych repertuaru.</summary>
internal static class ScreeningTranslator
{
    internal static PricedScreening ToPriced(ScreeningDetails details)
    {
        var basePrice = details.Format switch
        {
            "2D" => Money.Of("25.00"),
            "3D" => Money.Of("32.00"),
            _ => Money.Of("40.00"),
        };
        return new PricedScreening(basePrice, details.VipFromRow,
            details.GuestVisit ? Money.Of("5.00") : Money.Zero);
    }
}
