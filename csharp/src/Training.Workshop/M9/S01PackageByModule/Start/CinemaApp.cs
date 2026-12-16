using Training.Workshop.M9.S01PackageByModule.Start.Repository;
using Training.Workshop.M9.S01PackageByModule.Start.Service;

namespace Training.Workshop.M9.S01PackageByModule.Start;

/// <summary>
/// Start: przestrzenie nazw według warstw technicznych (Model, Repository, Service). Widać, jakich technik używa
/// aplikacja, ale nie widać, co robi. Każda zmiana biznesowa dotyka wszystkich trzech.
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
