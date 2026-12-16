namespace Training.Workshop.M9.S01PackageByModule.Step2.Repertoire;

/// <summary>Publiczne API modułu repertuaru. Tylko ten moduł zmienia liczbę wolnych miejsc.</summary>
public sealed class RepertoireModule
{
    private readonly ScreeningRepository _screenings;

    public RepertoireModule(ScreeningRepository screenings)
    {
        _screenings = screenings;
    }

    public string Listing() => string.Join("; ", _screenings.All().Select(s => $"{s.Title} {s.Price} ({s.FreeSeats})"));

    /// <summary>Oferta seansu albo null, gdy takiego seansu nie ma.</summary>
    public ScreeningOffer? Offer(string screeningId)
    {
        return _screenings.Find(screeningId) is { } screening
            ? new ScreeningOffer(screening.Title, screening.Price, screening.FreeSeats)
            : null;
    }

    public void TakeSeats(string screeningId, int seats)
    {
        if (_screenings.Find(screeningId) is not { } screening)
        {
            throw new ArgumentException("no screening " + screeningId);
        }
        _screenings.Save(screening with { FreeSeats = screening.FreeSeats - seats });
    }
}
