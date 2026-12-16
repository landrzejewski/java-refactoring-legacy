using Training.Workshop.M9.S02TableOwnership.Step3.Loyalty;
using Training.Workshop.M9.S02TableOwnership.Step3.Reporting;
using Training.Workshop.M9.S02TableOwnership.Step3.Sales;

namespace Training.Workshop.M9.S02TableOwnership.Step3;

/// <summary>
/// Krok 3 (rozwiązanie): nadal jedna baza, ale każdy moduł dostaje tylko swój schemat. Próba użycia
/// cudzej tabeli kończy się błędem od razu, a nie dopiero na przeglądzie kodu.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly LoyaltyModule _loyalty;
    private readonly SalesModule _sales;
    private readonly Reports _reports;

    public CinemaApp()
    {
        var database = new Database();
        _loyalty = new LoyaltyModule(new Schema(database, "loyalty", "loyalty_points"));
        _sales = new SalesModule(new Schema(database, "sales", "bookings"), _loyalty);
        _reports = new Reports(_sales);
    }

    public string Book(string email, int amount) => _sales.Book(email, amount);

    public string Pay(string bookingId) => _sales.Pay(bookingId);

    public string PayWithPoints(string bookingId) => _sales.PayWithPoints(bookingId);

    public int Points(string email) => _loyalty.Points(email);

    public string RevenueReport() => _reports.Revenue();
}
