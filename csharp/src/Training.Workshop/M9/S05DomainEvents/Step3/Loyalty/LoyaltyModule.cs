using Training.Workshop.M9.S05DomainEvents.Step3.Events;
using Training.Workshop.M9.S05DomainEvents.Step3.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Step3.Loyalty;

/// <summary>Odbiorca idempotentny: drugie dostarczenie tego samego zdarzenia niczego nie zmienia.</summary>
public sealed class LoyaltyModule
{
    private readonly Dictionary<string, int> _points = new();
    private readonly ProcessedEvents _processed = new();
    private readonly Faults _faults;

    public LoyaltyModule(Faults faults)
    {
        _faults = faults;
    }

    public void On(TicketsPaid @event)
    {
        if (_processed.Contains(@event.BookingId))
        {
            return;
        }
        _faults.CheckLoyalty();
        _points[@event.Email] = Points(@event.Email) + @event.Amount / 10;
        _processed.Add(@event.BookingId);
    }

    public int Points(string email) => _points.GetValueOrDefault(email, 0);
}
