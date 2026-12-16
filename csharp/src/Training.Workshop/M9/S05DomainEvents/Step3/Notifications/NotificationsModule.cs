using Training.Workshop.M9.S05DomainEvents.Step3.Events;
using Training.Workshop.M9.S05DomainEvents.Step3.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Step3.Notifications;

/// <summary>Odbiorca idempotentny: klient nie dostanie dwóch takich samych maili.</summary>
public sealed class NotificationsModule
{
    private readonly List<string> _mails = [];
    private readonly ProcessedEvents _processed = new();

    public void On(TicketsPaid @event)
    {
        if (_processed.Contains(@event.BookingId))
        {
            return;
        }
        _mails.Add(@event.Email + ": bilety " + @event.BookingId);
        _processed.Add(@event.BookingId);
    }

    public IReadOnlyList<string> Mails() => _mails.ToList();
}
