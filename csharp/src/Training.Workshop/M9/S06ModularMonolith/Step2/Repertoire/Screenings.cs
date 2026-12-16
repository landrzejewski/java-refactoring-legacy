namespace Training.Workshop.M9.S06ModularMonolith.Step2.Repertoire;

/// <summary>Właściciel danych o seansach. Nikt inny nie ma dostępu do tego słownika.</summary>
public sealed class Screenings
{
    private readonly Dictionary<string, Screening> _screenings = new();

    public void Add(string id, string title, int format,
        DateTime start, int rows, int seatsPerRow, int vipFromRow)
    {
        _screenings[id] = new Screening(title, format, start, rows, seatsPerRow, vipFromRow);
    }

    /// <summary>Seans albo null, gdy go nie ma.</summary>
    public Screening? Find(string screeningId) => _screenings.GetValueOrDefault(screeningId);

    /// <summary>Seans rezerwacji: musi istnieć, bo rezerwacja powstaje tylko na istniejący seans.</summary>
    public Screening Get(string screeningId) => _screenings[screeningId];

    public List<string> FreeSeats(string screeningId) => _screenings[screeningId].FreeSeats();
}
