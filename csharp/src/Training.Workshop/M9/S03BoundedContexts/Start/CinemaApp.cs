using Training.Workshop.M9.S03BoundedContexts.Start.Repertoire;
using Training.Workshop.M9.S03BoundedContexts.Start.Sales;
using Training.Workshop.M9.S03BoundedContexts.Start.Settlement;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Start;

/// <summary>Start: trzy moduły korzystają z jednej klasy Screening, więc każda jej zmiana dotyczy wszystkich naraz.</summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly RepertoireModule _repertoire = new();
    private readonly SalesModule _sales = new();
    private readonly Settlements _settlements = new();

    public string Poster(string screeningId) => _repertoire.Poster(screeningId);

    public string TicketPrice(string screeningId, int row) => _sales.TicketPrice(screeningId, row);

    public string Settle(string screeningId, string revenue) => _settlements.Settle(screeningId, Money.Of(revenue));
}
