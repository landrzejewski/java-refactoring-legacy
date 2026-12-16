using Training.Workshop.M9.S06ModularMonolith.Step4.Repertoire.Internal;

namespace Training.Workshop.M9.S06ModularMonolith.Step4.Repertoire;

/// <summary>Publiczne API repertuaru. Klasa Screening z mutowalnym stanem nie wychodzi poza ten moduł.</summary>
public sealed class Screenings
{
    private readonly Dictionary<string, Screening> _screenings = new();

    public void Add(string id, string title, int format,
        DateTime start, int rows, int seatsPerRow, int vipFromRow)
    {
        _screenings[id] = new Screening(title, format, start, rows, seatsPerRow, vipFromRow);
    }

    /// <summary>Opis seansu albo null, gdy go nie ma.</summary>
    public ScreeningInfo? Find(string screeningId) => _screenings.GetValueOrDefault(screeningId)?.Info();

    /// <summary>Opis seansu rezerwacji: musi istnieć, bo rezerwacja powstaje tylko na istniejący seans.</summary>
    public ScreeningInfo Get(string screeningId) => _screenings[screeningId].Info();

    public string? Refusal(string screeningId, string[] seats) => _screenings[screeningId].Refusal(seats);

    public void TakeSeats(string screeningId, string[] seats) => _screenings[screeningId].Take(seats);

    public void ReleaseSeats(string screeningId, string[] seats) => _screenings[screeningId].Release(seats);

    public List<string> FreeSeats(string screeningId) => _screenings[screeningId].FreeSeats();
}
