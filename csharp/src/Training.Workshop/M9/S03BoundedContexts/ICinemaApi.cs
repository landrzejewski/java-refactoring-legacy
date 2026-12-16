namespace Training.Workshop.M9.S03BoundedContexts;

/// <summary>Stabilny kontrakt sceny: plakat (repertuar), cena biletu (sprzedaż), rozliczenie z dystrybutorem (rozliczenia).</summary>
public interface ICinemaApi
{
    string Poster(string screeningId);

    string TicketPrice(string screeningId, int row);

    string Settle(string screeningId, string revenue);
}
