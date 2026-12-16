namespace Training.Workshop.M9.S04Aggregate;

/// <summary>Stabilny kontrakt sceny: rezerwacja miejsc na jeden seans w dwóch kanałach sprzedaży.</summary>
public interface ICinemaApi
{
    string BoxOffice(string customer, IReadOnlyList<string> seats);

    string Web(string customer, IReadOnlyList<string> seats);

    string Cancel(string reservationId);

    IReadOnlyList<string> TakenSeats();
}
