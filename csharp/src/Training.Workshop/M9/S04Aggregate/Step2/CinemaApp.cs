namespace Training.Workshop.M9.S04Aggregate.Step2;

/// <summary>
/// Krok 2: jeden graf obiektów rozpada się na dwa małe agregaty połączone identyfikatorem. Każdy ma własne
/// repozytorium. Repozytorium nie wykrywa jednak, że ktoś zmienił seans między odczytem a zapisem.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private const string ScreeningId = "S1";

    private readonly ScreeningRepository _screenings = new();
    private readonly ReservationRepository _reservations = new();
    private int _sequence = 1;

    public string BoxOffice(string customer, IReadOnlyList<string> seats) => Reserve(customer, seats);

    public string Web(string customer, IReadOnlyList<string> seats) => Reserve(customer, seats);

    public string Cancel(string reservationId)
    {
        var reservation = _reservations.Find(reservationId);
        if (reservation == null)
        {
            return "ERROR: no reservation " + reservationId;
        }
        var screening = _screenings.Find(reservation.ScreeningId);
        screening.Release(reservation.Seats);
        _screenings.Save(screening);
        _reservations.Delete(reservationId);
        return "CANCELLED " + reservationId;
    }

    public IReadOnlyList<string> TakenSeats() => _screenings.Find(ScreeningId).TakenSeats();

    private string Reserve(string customer, IReadOnlyList<string> seats)
    {
        var id = "R" + _sequence++;
        try
        {
            var screening = _screenings.Find(ScreeningId);
            screening.Occupy(customer, seats);
            _screenings.Save(screening);
        }
        catch (ReservationRefusedException refused)
        {
            return "ERROR: " + refused.Message;
        }
        _reservations.Save(new Reservation(id, ScreeningId, customer, seats.ToList()));
        return id + " " + string.Join(",", seats);
    }
}
