using Training.Workshop.M9.S03BoundedContexts.Step1.Repertoire;
using Training.Workshop.M9.S03BoundedContexts.Step1.Sales;
using Training.Workshop.M9.S03BoundedContexts.Step1.Settlement;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step1;

/// <summary>
/// Krok 1: sprzedaż i rozliczenia dostają własne modele (PricedScreening, LicensedScreening) z polami i regułami,
/// których naprawdę używają. Na razie oba powstają ze wspólnego Screening, więc krok jest mały.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly RepertoireModule _repertoire = new();
    private readonly SalesModule _sales = new();
    private readonly Settlements _settlements = new();

    public string Poster(string screeningId) => _repertoire.Poster(screeningId);

    public string TicketPrice(string screeningId, int row) => _sales.TicketPrice(screeningId, row);

    public string Settle(string screeningId, string revenue) => _settlements.Settle(screeningId, Money.Of(revenue));
}
