namespace Training.Workshop.M9.S01PackageByModule.Step1.Repertoire;

public sealed class RepertoireService
{
    private readonly ScreeningRepository _screenings;

    public RepertoireService(ScreeningRepository screenings)
    {
        _screenings = screenings;
    }

    public string Listing() => string.Join("; ", _screenings.All().Select(s => $"{s.Title} {s.Price} ({s.FreeSeats})"));
}
