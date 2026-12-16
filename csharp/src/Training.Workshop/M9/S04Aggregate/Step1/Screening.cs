using System.Globalization;

namespace Training.Workshop.M9.S04Aggregate.Step1;

/// <summary>
/// Korzeń agregatu: jedyna droga do zmiany miejsc. Reguły są w jednym miejscu, a metoda Reserve
/// albo wykonuje całą zmianę, albo rzuca wyjątek i niczego nie zmienia.
/// </summary>
public sealed class Screening
{
    private const int Rows = 3;
    private const int SeatsPerRow = 4;
    private const int LimitPerCustomer = 6;

    private readonly SortedSet<string> _taken = new(StringComparer.Ordinal);
    private readonly List<Reservation> _reservations = [];

    public Reservation Reserve(string id, string customer, IReadOnlyList<string> seats)
    {
        foreach (var seat in seats)
        {
            if (!Exists(seat))
            {
                throw new ReservationRefusedException("no such seat " + seat);
            }
            if (_taken.Contains(seat))
            {
                throw new ReservationRefusedException("seat taken " + seat);
            }
        }
        if (SeatsOf(customer) + seats.Count > LimitPerCustomer)
        {
            throw new ReservationRefusedException("limit " + LimitPerCustomer + " seats");
        }
        _taken.UnionWith(seats);
        var reservation = new Reservation(id, this, customer, seats.ToList());
        _reservations.Add(reservation);
        return reservation;
    }

    public void Cancel(string reservationId)
    {
        var reservation = _reservations.Find(candidate => candidate.Id == reservationId)
            ?? throw new ReservationRefusedException("no reservation " + reservationId);
        _taken.ExceptWith(reservation.Seats);
        _reservations.Remove(reservation);
    }

    public IReadOnlyList<string> TakenSeats() => _taken.ToList();

    private static bool Exists(string seat)
    {
        return seat[0] - 'A' < SeatsPerRow && int.Parse(seat[1..], CultureInfo.InvariantCulture) <= Rows;
    }

    private int SeatsOf(string customer)
    {
        return _reservations
            .Where(reservation => reservation.Customer == customer)
            .Sum(reservation => reservation.Seats.Count);
    }
}
