using Training.Workshop.M9.S03BoundedContexts.Step3.Repertoire;
using Training.Workshop.M9.S03BoundedContexts.Step3.Sales;
using Training.Workshop.M9.S03BoundedContexts.Step3.Settlement;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step3;

/// <summary>
/// Krok 3 (rozwiązanie): tabelę zna tylko repertuar, jej właściciel. Pozostałe konteksty dostają od niego
/// opublikowany ScreeningDetails i tłumaczą go na swój język we własnej warstwie antykorupcyjnej.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly RepertoireModule _repertoire = new();
    private readonly SalesModule _sales;
    private readonly Settlements _settlements;

    public CinemaApp()
    {
        _sales = new SalesModule(_repertoire);
        _settlements = new Settlements(_repertoire);
    }

    public string Poster(string screeningId) => _repertoire.Poster(screeningId);

    public string TicketPrice(string screeningId, int row) => _sales.TicketPrice(screeningId, row);

    public string Settle(string screeningId, string revenue) => _settlements.Settle(screeningId, Money.Of(revenue));
}
