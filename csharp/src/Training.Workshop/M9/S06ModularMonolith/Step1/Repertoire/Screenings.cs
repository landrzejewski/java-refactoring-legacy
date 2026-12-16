namespace Training.Workshop.M9.S06ModularMonolith.Step1.Repertoire;

/// <summary>Repertuar: seanse i wolne miejsca. Seans to nadal tablica object?[] we wspólnej bazie.</summary>
public sealed class Screenings
{
    public void Add(string id, string title, int format,
        DateTime start, int rows, int seatsPerRow, int vipFromRow)
    {
        LegacyDb.Screenings[id] = [title, format, start, rows,
            seatsPerRow, vipFromRow, new HashSet<string>()];
    }

    public List<string> FreeSeats(string screeningId)
    {
        var s = LegacyDb.Screenings[screeningId];
        var free = new List<string>();
        var taken = (HashSet<string>)s[6]!;
        for (int r = 1; r <= (int)s[3]!; r++)
        {
            for (int c = 0; c < (int)s[4]!; c++)
            {
                string seat = "" + (char)('A' + c) + r;
                if (!taken.Contains(seat))
                {
                    free.Add(seat);
                }
            }
        }
        return free;
    }
}
