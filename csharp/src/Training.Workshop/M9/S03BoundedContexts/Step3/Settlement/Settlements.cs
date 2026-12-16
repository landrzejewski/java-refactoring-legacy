using Training.Workshop.M9.S03BoundedContexts.Step3.Repertoire;
using Training.Workshop.Shared;

namespace Training.Workshop.M9.S03BoundedContexts.Step3.Settlement;

public sealed class Settlements
{
    private readonly RepertoireModule _repertoire;

    public Settlements(RepertoireModule repertoire)
    {
        _repertoire = repertoire;
    }

    public string Settle(string screeningId, Money revenue)
    {
        var screening = LicenceTranslator.ToLicensed(_repertoire.Details(screeningId));
        return screening.Distributor + ": " + screening.ContractTitle + " " + screening.DistributorShare(revenue);
    }
}
