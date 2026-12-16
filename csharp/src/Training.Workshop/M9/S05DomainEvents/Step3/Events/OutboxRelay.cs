using Training.Workshop.M9.S05DomainEvents.Step3.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Step3.Events;

/// <summary>
/// Osobny proces, który przenosi zdarzenia ze skrzynki do odbiorców. Najpierw dostarcza, potem zapisuje,
/// że dostarczył, więc po awarii wyśle zdarzenie ponownie (dostarczenie co najmniej raz).
/// </summary>
public sealed class OutboxRelay
{
    private readonly Outbox _outbox;
    private readonly EventBus<TicketsPaid> _events;
    private readonly Faults _faults;

    public OutboxRelay(Outbox outbox, EventBus<TicketsPaid> events, Faults faults)
    {
        _outbox = outbox;
        _events = events;
        _faults = faults;
    }

    /// <summary>Dostarcza zaległe zdarzenia po kolei. Pierwszy błąd przerywa pracę do następnego uruchomienia.</summary>
    public void Run()
    {
        while (_outbox.Next() is { } @event)
        {
            try
            {
                _events.Publish(@event);
            }
            catch (Exception)
            {
                return;
            }
            if (_faults.CrashesNow())
            {
                return;
            }
            _outbox.MarkDelivered(@event);
        }
    }
}
