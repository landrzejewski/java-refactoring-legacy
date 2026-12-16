using Training.Workshop.M9.S01PackageByModule.Step3.Loyalty;
using Training.Workshop.M9.S01PackageByModule.Step3.Repertoire;
using Training.Workshop.M9.S01PackageByModule.Step3.Sales;

namespace Training.Workshop.M9.S01PackageByModule.Step3;

/// <summary>
/// Krok 3 (rozwiązanie): repozytoria i wewnętrzne rekordy leżą w podprzestrzeni Internal swojego modułu, a moduł
/// sam tworzy swoje wnętrze. W produkcji moduł byłby osobnym projektem (csproj) i wtedy <c>internal</c> sprawdza
/// kompilator. Tu wszystkie moduły są w jednym projekcie, więc granicy i listy dozwolonych zależności pilnuje
/// test architektury.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly RepertoireModule _repertoire = new();
    private readonly LoyaltyModule _loyalty = new();
    private readonly SalesModule _sales;

    public CinemaApp()
    {
        _sales = new SalesModule(_repertoire, _loyalty);
    }

    public string Repertoire() => _repertoire.Listing();

    public string Sell(string screeningId, string email, int tickets) => _sales.Sell(screeningId, email, tickets);

    public int Points(string email) => _loyalty.Points(email);
}
