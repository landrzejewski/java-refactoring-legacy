namespace Training.Workshop.M9.S04Aggregate.Step3;

/// <summary>
/// Krok 3 (rozwiązanie): jedna transakcja zmienia jeden agregat. Zapis seansu sprawdza wersję, a gdy ktoś
/// nas wyprzedził, wczytujemy seans ponownie. Dopiero po zajęciu miejsc powstaje osobny agregat Reservation.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private const string ScreeningId = "S1";
    private const int MaxAttempts = 3;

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
        ChangeScreening(reservation.ScreeningId, screening => screening.Release(reservation.Seats));
        _reservations.Delete(reservationId);
        return "CANCELLED " + reservationId;
    }

    public IReadOnlyList<string> TakenSeats() => _screenings.Find(ScreeningId).TakenSeats();

    private string Reserve(string customer, IReadOnlyList<string> seats)
    {
        var id = "R" + _sequence++;
        try
        {
            ChangeScreening(ScreeningId, screening => screening.Occupy(customer, seats));
        }
        catch (ReservationRefusedException refused)
        {
            return "ERROR: " + refused.Message;
        }
        _reservations.Save(new Reservation(id, ScreeningId, customer, seats.ToList()));
        return id + " " + string.Join(",", seats);
    }

    /// <summary>
    /// Transakcja na jednym agregacie: odczyt, zmiana, zapis. Po konflikcie decyzja zapada na świeżych danych.
    /// </summary>
    private void ChangeScreening(string screeningId, Action<Screening> change)
    {
        for (int attempt = 1; ; attempt++)
        {
            var screening = _screenings.Find(screeningId);
            change(screening);
            try
            {
                _screenings.Save(screening);
                return;
            }
            catch (ConcurrentChangeException) when (attempt < MaxAttempts)
            {
                // ktoś nas wyprzedził: kolejna próba
            }
        }
    }
}
