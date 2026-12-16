using Training.Workshop.M9.S03BoundedContexts.Step1.Model;

namespace Training.Workshop.M9.S03BoundedContexts.Step1.Repertoire;

public sealed class RepertoireModule
{
    public string Poster(string screeningId)
    {
        var screening = new Screening(ScreeningTable.Find(screeningId));
        return screening.Title + ", " + screening.Hall + ", " + screening.Format
            + (screening.IsSpecial ? ", spotkanie z gościem" : "");
    }
}
