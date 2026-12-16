using Training.Workshop.M9.S05DomainEvents.Step2.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Step2.Loyalty;

public sealed class LoyaltyModule
{
    private readonly Dictionary<string, int> _points = new();
    private readonly Faults _faults;

    public LoyaltyModule(Faults faults)
    {
        _faults = faults;
    }

    public void On(TicketsPaid @event)
    {
        _faults.CheckLoyalty();
        _points[@event.Email] = Points(@event.Email) + @event.Amount / 10;
    }

    public int Points(string email) => _points.GetValueOrDefault(email, 0);
}
