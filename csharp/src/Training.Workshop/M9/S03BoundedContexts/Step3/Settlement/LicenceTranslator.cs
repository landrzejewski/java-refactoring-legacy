using Training.Workshop.M9.S03BoundedContexts.Step3.Repertoire;

namespace Training.Workshop.M9.S03BoundedContexts.Step3.Settlement;

/// <summary>Warstwa antykorupcyjna rozliczeń: tu zapada decyzja, że pokaz z gościem rozliczamy stałą stawką.</summary>
internal static class LicenceTranslator
{
    internal static LicensedScreening ToLicensed(ScreeningDetails details)
    {
        var contractTitle = details.OriginalTitle ?? details.Title;
        return new LicensedScreening(details.Distributor, contractTitle, details.Week, details.GuestVisit);
    }
}
