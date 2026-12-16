using Training.Workshop.M9.S03BoundedContexts.Step2.Repertoire;
using Training.Workshop.M9.S03BoundedContexts.Step2.Sales;
using Training.Workshop.M9.S03BoundedContexts.Step2.Settlement;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step2;

/// <summary>
/// Krok 2: każdy moduł sam czyta ze wspólnej tabeli te kolumny, których potrzebuje, i od razu tworzy własny model.
/// Nikt nie używa już wspólnej klasy Screening, więc znika razem z przestrzenią nazw Model.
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
