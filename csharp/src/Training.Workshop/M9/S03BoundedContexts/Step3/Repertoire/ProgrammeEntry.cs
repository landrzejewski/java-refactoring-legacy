namespace Training.Workshop.M9.S03BoundedContexts.Step3.Repertoire;

/// <summary>Seans w języku repertuaru: pozycja programu, którą widać na plakacie.</summary>
internal sealed record ProgrammeEntry(string Title, string Hall, string Format, bool GuestVisit)
{
    internal string Poster() => Title + ", " + Hall + ", " + Format + (GuestVisit ? ", spotkanie z gościem" : "");
}
