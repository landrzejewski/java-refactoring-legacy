using Training.Workshop.M9.S03BoundedContexts.Step3.Repertoire;

namespace Training.Workshop.M9.S03BoundedContexts.Step3.Sales;

public sealed class SalesModule
{
    private readonly RepertoireModule _repertoire;

    public SalesModule(RepertoireModule repertoire)
    {
        _repertoire = repertoire;
    }

    public string TicketPrice(string screeningId, int row)
    {
        return ScreeningTranslator.ToPriced(_repertoire.Details(screeningId)).PriceFor(row).ToString();
    }
}
