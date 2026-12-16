using System.Globalization;

namespace Training.Workshop.M9.S04Aggregate.Start;

/// <summary>Sklep internetowy: druga kopia tych samych reguł, zapisana trochę inaczej.</summary>
internal sealed class WebShop
{
    private readonly Screening _screening;

    internal WebShop(Screening screening)
    {
        _screening = screening;
    }

    internal string Reserve(string id, string customer, IReadOnlyList<string> seats)
    {
        foreach (var seat in seats)
        {
            bool exists = seat[0] < 'A' + _screening.SeatsPerRow
                && int.Parse(seat[1..], CultureInfo.InvariantCulture) <= _screening.Rows;
            if (!exists)
            {
                // miejsca dodane przed chwilą trzeba ręcznie wycofać
                _screening.Taken.ExceptWith(seats.TakeWhile(added => added != seat));
                return "ERROR: no such seat " + seat;
            }
            if (!_screening.Taken.Add(seat))
            {
                _screening.Taken.ExceptWith(seats.TakeWhile(added => added != seat));
                return "ERROR: seat taken " + seat;
            }
        }
        int already = _screening.Reservations
            .Where(reservation => reservation.Customer == customer)
            .Sum(reservation => reservation.Seats.Count);
        if (already + seats.Count > 6)
        {
            _screening.Taken.ExceptWith(seats);
            return "ERROR: limit 6 seats";
        }
        _screening.Reservations.Add(new Reservation(id, _screening, customer, seats));
        return id + " " + string.Join(",", seats);
    }
}
