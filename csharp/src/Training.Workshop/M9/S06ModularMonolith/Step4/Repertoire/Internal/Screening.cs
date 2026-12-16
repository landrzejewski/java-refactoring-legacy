namespace Training.Workshop.M9.S06ModularMonolith.Step4.Repertoire.Internal;

/// <summary>Wnętrze modułu: sam pilnuje, które miejsca istnieją i które są zajęte.</summary>
internal sealed class Screening
{
    private readonly string _title;
    private readonly int _format;
    private readonly DateTime _start;
    private readonly int _rows;
    private readonly int _seatsPerRow;
    private readonly int _vipFromRow;
    private readonly HashSet<string> _taken = [];

    internal Screening(string title, int format, DateTime start, int rows, int seatsPerRow, int vipFromRow)
    {
        _title = title;
        _format = format;
        _start = start;
        _rows = rows;
        _seatsPerRow = seatsPerRow;
        _vipFromRow = vipFromRow;
    }

    internal ScreeningInfo Info() => new(_title, _format, _start, _vipFromRow);

    /// <summary>Powód, dla którego nie można zająć miejsc, albo null, gdy wszystkie są dostępne.</summary>
    internal string? Refusal(string[] seats)
    {
        foreach (var seat in seats)
        {
            if (_taken.Contains(seat))
            {
                return "seat taken " + seat;
            }
            if (int.Parse(seat.Substring(1)) > _rows || seat[0] - 'A' >= _seatsPerRow)
            {
                return "no such seat " + seat;
            }
        }
        return null;
    }

    internal void Take(string[] seats)
    {
        _taken.UnionWith(seats);
    }

    internal void Release(string[] seats)
    {
        _taken.ExceptWith(seats);
    }

    internal List<string> FreeSeats()
    {
        var free = new List<string>();
        for (int row = 1; row <= _rows; row++)
        {
            for (int column = 0; column < _seatsPerRow; column++)
            {
                string seat = "" + (char)('A' + column) + row;
                if (!_taken.Contains(seat))
                {
                    free.Add(seat);
                }
            }
        }
        return free;
    }
}
