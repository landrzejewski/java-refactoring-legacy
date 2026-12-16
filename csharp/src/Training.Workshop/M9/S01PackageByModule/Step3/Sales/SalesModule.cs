using Training.Workshop.M9.S01PackageByModule.Step3.Loyalty;
using Training.Workshop.M9.S01PackageByModule.Step3.Repertoire;
using Training.Workshop.M9.S01PackageByModule.Step3.Sales.Internal;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Step3.Sales;

/// <summary>Publiczne API sprzedaży. Zna sąsiadów tylko przez ich API.</summary>
public sealed class SalesModule
{
    private readonly RepertoireModule _repertoire;
    private readonly LoyaltyModule _loyalty;
    private readonly SaleRepository _sales = new();

    public SalesModule(RepertoireModule repertoire, LoyaltyModule loyalty)
    {
        _repertoire = repertoire;
        _loyalty = loyalty;
    }

    public string Sell(string screeningId, string email, int tickets)
    {
        ScreeningOffer? offer = _repertoire.Offer(screeningId);
        if (offer == null)
        {
            return "ERROR: no screening " + screeningId;
        }
        if (offer.FreeSeats < tickets)
        {
            return "ERROR: only " + offer.FreeSeats + " seats left";
        }
        _repertoire.TakeSeats(screeningId, tickets);
        Money total = offer.Price.Times(tickets);
        if (tickets >= 10)
        {
            total = total.Minus(total.Percent(10));
        }
        _sales.Add(new Sale(screeningId, email, tickets, total));
        int earned = _loyalty.Award(email, total);
        return $"SOLD {offer.Title} x{tickets} {total}, points +{earned}";
    }
}
