using Training.Workshop.M9.S01PackageByModule.Step1.Loyalty;
using Training.Workshop.M9.S01PackageByModule.Step1.Repertoire;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S01PackageByModule.Step1.Sales;

/// <summary>Sprzedaż sama zmienia liczbę wolnych miejsc i sama nalicza punkty, bo każde repozytorium jest publiczne.</summary>
public sealed class SalesService
{
    private readonly ScreeningRepository _screenings;
    private readonly SaleRepository _sales;
    private readonly LoyaltyRepository _loyalty;

    public SalesService(ScreeningRepository screenings, SaleRepository sales, LoyaltyRepository loyalty)
    {
        _screenings = screenings;
        _sales = sales;
        _loyalty = loyalty;
    }

    public string Sell(string screeningId, string email, int tickets)
    {
        Screening? screening = _screenings.Find(screeningId);
        if (screening == null)
        {
            return "ERROR: no screening " + screeningId;
        }
        if (screening.FreeSeats < tickets)
        {
            return "ERROR: only " + screening.FreeSeats + " seats left";
        }
        _screenings.Save(screening with { FreeSeats = screening.FreeSeats - tickets });
        Money total = screening.Price.Times(tickets);
        if (tickets >= 10)
        {
            total = total.Minus(total.Percent(10));
        }
        _sales.Add(new Sale(screeningId, email, tickets, total));
        int earned = (int)total.Amount / 10;
        _loyalty.Save(email, _loyalty.Find(email) + earned);
        return $"SOLD {screening.Title} x{tickets} {total}, points +{earned}";
    }
}
