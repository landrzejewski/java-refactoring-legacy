using Training.Workshop.M9.S01PackageByModule.Start.Repository;

namespace Training.Workshop.M9.S01PackageByModule.Start.Service;

public sealed class RepertoireService
{
    private readonly ScreeningRepository _screenings;

    public RepertoireService(ScreeningRepository screenings)
    {
        _screenings = screenings;
    }

    public string Listing() => string.Join("; ", _screenings.All().Select(s => $"{s.Title} {s.Price} ({s.FreeSeats})"));
}
