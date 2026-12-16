using Training.Workshop.M9.S02TableOwnership.Step1.Loyalty;
using Training.Workshop.M9.S02TableOwnership.Step1.Reporting;
using Training.Workshop.M9.S02TableOwnership.Step1.Sales;

namespace Training.Workshop.M9.S02TableOwnership.Step1;

/// <summary>
/// Krok 1: do tabeli pisze tylko jej właściciel. Rezerwację opłaca zawsze sprzedaż, a punkty zmienia
/// zawsze program lojalnościowy. Zależność między modułami widać teraz w dyrektywach using, a nie tylko w bazie.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly LoyaltyModule _loyalty;
    private readonly SalesModule _sales;
    private readonly Reports _reports;

    public CinemaApp()
    {
        var database = new Database();
        _loyalty = new LoyaltyModule(database);
        _sales = new SalesModule(database, _loyalty);
        _reports = new Reports(database);
    }

    public string Book(string email, int amount) => _sales.Book(email, amount);

    public string Pay(string bookingId) => _sales.Pay(bookingId);

    public string PayWithPoints(string bookingId) => _sales.PayWithPoints(bookingId);

    public int Points(string email) => _loyalty.Points(email);

    public string RevenueReport() => _reports.Revenue();
}
