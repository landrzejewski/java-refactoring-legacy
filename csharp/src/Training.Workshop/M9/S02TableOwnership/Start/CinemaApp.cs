using Training.Workshop.M9.S02TableOwnership.Start.Loyalty;
using Training.Workshop.M9.S02TableOwnership.Start.Reporting;
using Training.Workshop.M9.S02TableOwnership.Start.Sales;

namespace Training.Workshop.M9.S02TableOwnership.Start;

/// <summary>
/// Start: przestrzenie nazw są już podzielone na moduły i nie mają między sobą ani jednej dyrektywy using.
/// Mimo to moduły są mocno sprzężone, bo spotykają się w tabelach wspólnej bazy.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly SalesModule _sales;
    private readonly LoyaltyModule _loyalty;
    private readonly Reports _reports;

    public CinemaApp()
    {
        var database = new Database();
        _sales = new SalesModule(database);
        _loyalty = new LoyaltyModule(database);
        _reports = new Reports(database);
    }

    public string Book(string email, int amount) => _sales.Book(email, amount);

    public string Pay(string bookingId) => _sales.Pay(bookingId);

    public string PayWithPoints(string bookingId) => _loyalty.PayWithPoints(bookingId);

    public int Points(string email) => _loyalty.Points(email);

    public string RevenueReport() => _reports.Revenue();
}
