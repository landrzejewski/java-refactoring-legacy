using Training.Workshop.M9.S03BoundedContexts.Start.Model;

namespace Training.Workshop.M9.S03BoundedContexts.Start.Sales;

public sealed class SalesModule
{
    public string TicketPrice(string screeningId, int row)
    {
        var screening = new Screening(ScreeningTable.Find(screeningId));
        return screening.Price(row).ToString();
    }
}
