namespace Training.Workshop.M9.S04Aggregate.Step1;

/// <summary>
/// Krok 1: reguły z kasy, sklepu i anulowania są w jednej klasie Screening (korzeń agregatu).
/// Oba kanały tylko przekazują polecenie i tłumaczą odmowę na komunikat.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly Screening _screening = new();
    private int _sequence = 1;

    public string BoxOffice(string customer, IReadOnlyList<string> seats) => Reserve(customer, seats);

    public string Web(string customer, IReadOnlyList<string> seats) => Reserve(customer, seats);

    public string Cancel(string reservationId)
    {
        try
        {
            _screening.Cancel(reservationId);
            return "CANCELLED " + reservationId;
        }
        catch (ReservationRefusedException refused)
        {
            return "ERROR: " + refused.Message;
        }
    }

    public IReadOnlyList<string> TakenSeats() => _screening.TakenSeats();

    private string Reserve(string customer, IReadOnlyList<string> seats)
    {
        try
        {
            var reservation = _screening.Reserve("R" + _sequence++, customer, seats);
            return reservation.Id + " " + string.Join(",", reservation.Seats);
        }
        catch (ReservationRefusedException refused)
        {
            return "ERROR: " + refused.Message;
        }
    }
}
