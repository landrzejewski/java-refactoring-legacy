namespace Training.Workshop.M9.S06ModularMonolith.Step2.Repertoire;

/// <summary>Seans zamiast object?[]: sam pilnuje, które miejsca istnieją i które są zajęte.</summary>
public sealed class Screening
{
    private readonly int _rows;
    private readonly int _seatsPerRow;
    private readonly HashSet<string> _taken = [];

    internal Screening(string title, int format, DateTime start, int rows, int seatsPerRow, int vipFromRow)
    {
        Title = title;
        Format = format;
        Start = start;
        _rows = rows;
        _seatsPerRow = seatsPerRow;
        VipFromRow = vipFromRow;
    }

    public string Title { get; }

    public int Format { get; }

    public DateTime Start { get; }

    public int VipFromRow { get; }

    /// <summary>Powód, dla którego nie można zająć miejsc, albo null, gdy wszystkie są dostępne.</summary>
    public string? Refusal(string[] seats)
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

    public void Take(string[] seats)
    {
        _taken.UnionWith(seats);
    }

    public void Release(string[] seats)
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
