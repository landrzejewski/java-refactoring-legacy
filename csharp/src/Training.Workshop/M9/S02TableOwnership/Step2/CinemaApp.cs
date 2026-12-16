using Training.Workshop.M9.S02TableOwnership.Step2.Loyalty;
using Training.Workshop.M9.S02TableOwnership.Step2.Reporting;
using Training.Workshop.M9.S02TableOwnership.Step2.Sales;

namespace Training.Workshop.M9.S02TableOwnership.Step2;

/// <summary>
/// Krok 2: także odczyt idzie przez właściciela. Raport dostaje od sprzedaży gotowe rekordy PaidBooking,
/// więc nie zna nazw kolumn ani statusów. Każdą tabelę zna już tylko jeden moduł.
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
        _reports = new Reports(_sales);
    }

    public string Book(string email, int amount) => _sales.Book(email, amount);

    public string Pay(string bookingId) => _sales.Pay(bookingId);

    public string PayWithPoints(string bookingId) => _sales.PayWithPoints(bookingId);

    public int Points(string email) => _loyalty.Points(email);

    public string RevenueReport() => _reports.Revenue();
}
