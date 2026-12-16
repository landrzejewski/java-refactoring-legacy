using Training.Workshop.M9.S03BoundedContexts.Start.Model;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Start.Settlement;

public sealed class Settlements
{
    public string Settle(string screeningId, Money revenue)
    {
        var screening = new Screening(ScreeningTable.Find(screeningId));
        var title = screening.OriginalTitle ?? screening.Title;
        return screening.Distributor + ": " + title + " " + revenue.Percent(screening.DistributorPercent());
    }
}
