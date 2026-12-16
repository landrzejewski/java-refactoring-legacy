using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step2.Sales;

/// <summary>Seans w języku sprzedaży: ma cenę, próg miejsc VIP i dopłatę za wydarzenie.</summary>
internal sealed record PricedScreening(Money BasePrice, int VipFromRow, Money EventSurcharge)
{
    internal Money PriceFor(int seatRow)
    {
        var price = seatRow >= VipFromRow ? BasePrice.Plus(Money.Of("10.00")) : BasePrice;
        return price.Plus(EventSurcharge);
    }
}
