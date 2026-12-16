using Training.Workshop.M9.S01PackageByModule.Step2.Loyalty;
using Training.Workshop.M9.S01PackageByModule.Step2.Repertoire;
using Training.Workshop.M9.S01PackageByModule.Step2.Sales;

namespace Training.Workshop.M9.S01PackageByModule.Step2;

/// <summary>
/// Krok 2: każdy moduł ma jedną klasę wejściową (RepertoireModule, SalesModule, LoyaltyModule). Sprzedaż prosi
/// sąsiadów o wykonanie operacji, zamiast zmieniać ich dane. Repozytoria są jednak nadal publiczne.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly RepertoireModule _repertoire;
    private readonly LoyaltyModule _loyalty;
    private readonly SalesModule _sales;

    public CinemaApp()
    {
        _repertoire = new RepertoireModule(new ScreeningRepository());
        _loyalty = new LoyaltyModule(new LoyaltyRepository());
        _sales = new SalesModule(_repertoire, _loyalty, new SaleRepository());
    }

    public string Repertoire() => _repertoire.Listing();

    public string Sell(string screeningId, string email, int tickets) => _sales.Sell(screeningId, email, tickets);

    public int Points(string email) => _loyalty.Points(email);
}
