using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step2.Settlement;

/// <summary>Seans w języku rozliczeń: ma dystrybutora, tytuł z umowy i tydzień licencji. Nie wie nic o sali ani cenie.</summary>
internal sealed record LicensedScreening(string Distributor, string ContractTitle, int Week, bool FlatRate)
{
    internal Money DistributorShare(Money revenue) => revenue.Percent(SharePercent());

    private int SharePercent()
    {
        if (FlatRate || Week == 1)
        {
            return 50;
        }
        return Week == 2 ? 40 : 35;
    }
}
