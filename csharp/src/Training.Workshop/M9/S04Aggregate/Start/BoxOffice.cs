using System.Globalization;

namespace Training.Workshop.M9.S04Aggregate.Start;

/// <summary>Kasa: pierwsza kopia reguł "miejsce istnieje", "miejsce jest wolne", "najwyżej 6 miejsc na klienta".</summary>
internal sealed class BoxOffice
{
    private readonly Screening _screening;

    internal BoxOffice(Screening screening)
    {
        _screening = screening;
    }

    internal string Reserve(string id, string customer, IReadOnlyList<string> seats)
    {
        foreach (var seat in seats)
        {
            if (seat[0] - 'A' >= _screening.SeatsPerRow
                || int.Parse(seat[1..], CultureInfo.InvariantCulture) > _screening.Rows)
            {
                return "ERROR: no such seat " + seat;
            }
            if (_screening.Taken.Contains(seat))
            {
                return "ERROR: seat taken " + seat;
            }
        }
        int already = 0;
        foreach (var reservation in _screening.Reservations)
        {
            if (reservation.Customer == customer)
            {
                already += reservation.Seats.Count;
            }
        }
        if (already + seats.Count > 6)
        {
            return "ERROR: limit 6 seats";
        }
        _screening.Taken.UnionWith(seats);
        _screening.Reservations.Add(new Reservation(id, _screening, customer, seats));
        return id + " " + string.Join(",", seats);
    }
}
