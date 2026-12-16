using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step2.Settlement;

public sealed class Settlements
{
    public string Settle(string screeningId, Money revenue)
    {
        var screening = Licensed(ScreeningTable.Find(screeningId));
        return screening.Distributor + ": " + screening.ContractTitle + " " + screening.DistributorShare(revenue);
    }

    /// <summary>Tłumaczenie wiersza na model rozliczeń.</summary>
    private static LicensedScreening Licensed(ScreeningRow row)
    {
        return new LicensedScreening(row.Distributor, row.OriginalTitle ?? row.Title, row.Week, row.Special);
    }
}
