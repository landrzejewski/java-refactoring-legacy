namespace Training.Workshop.M9.S04Aggregate.Start;

/// <summary>Start: spójności miejsc pilnują trzy klasy (kasa, sklep i anulowanie tutaj), każda po swojemu.</summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly Screening _screening = new();
    private readonly BoxOffice _boxOffice;
    private readonly WebShop _webShop;
    private int _sequence = 1;

    public CinemaApp()
    {
        _boxOffice = new BoxOffice(_screening);
        _webShop = new WebShop(_screening);
    }

    public string BoxOffice(string customer, IReadOnlyList<string> seats)
    {
        return _boxOffice.Reserve("R" + _sequence++, customer, seats);
    }

    public string Web(string customer, IReadOnlyList<string> seats)
    {
        return _webShop.Reserve("R" + _sequence++, customer, seats);
    }

    public string Cancel(string reservationId)
    {
        foreach (var reservation in _screening.Reservations)
        {
            if (reservation.Id == reservationId)
            {
                _screening.Taken.ExceptWith(reservation.Seats);
                _screening.Reservations.Remove(reservation);
                return "CANCELLED " + reservationId;
            }
        }
        return "ERROR: no reservation " + reservationId;
    }

    public IReadOnlyList<string> TakenSeats() => _screening.Taken.ToList();
}
