using Training.Workshop.M9.S01PackageByModule.Step1.Loyalty;
using Training.Workshop.M9.S01PackageByModule.Step1.Repertoire;
using Training.Workshop.M9.S01PackageByModule.Step1.Sales;

namespace Training.Workshop.M9.S01PackageByModule.Step1;

/// <summary>
/// Krok 1: te same klasy w przestrzeniach nazw nazwanych od obszarów biznesu (Move Class). Kod metod bez zmian.
/// Teraz widać prawdziwy problem: sprzedaż sięga do repozytoriów dwóch innych modułów.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly RepertoireService _repertoire;
    private readonly SalesService _sales;
    private readonly LoyaltyService _loyalty;

    public CinemaApp()
    {
        var screenings = new ScreeningRepository();
        var points = new LoyaltyRepository();
        _repertoire = new RepertoireService(screenings);
        _sales = new SalesService(screenings, new SaleRepository(), points);
        _loyalty = new LoyaltyService(points);
    }

    public string Repertoire() => _repertoire.Listing();

    public string Sell(string screeningId, string email, int tickets) => _sales.Sell(screeningId, email, tickets);

    public int Points(string email) => _loyalty.Points(email);
}
