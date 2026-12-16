using Training.Workshop.M9.S03BoundedContexts.Step1.Model;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step1.Settlement;

public sealed class Settlements
{
    public string Settle(string screeningId, Money revenue)
    {
        var screening = Licensed(new Screening(ScreeningTable.Find(screeningId)));
        return screening.Distributor + ": " + screening.ContractTitle + " " + screening.DistributorShare(revenue);
    }

    /// <summary>Tłumaczenie wspólnego modelu na model rozliczeń.</summary>
    private static LicensedScreening Licensed(Screening screening)
    {
        var contractTitle = screening.OriginalTitle ?? screening.Title;
        return new LicensedScreening(screening.Distributor, contractTitle, screening.Week, screening.IsSpecial);
    }
}
