using Training.Workshop.M9.S05DomainEvents.Step1.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Step1.Notifications;

public sealed class NotificationsModule
{
    private readonly List<string> _mails = [];

    public void On(TicketsPaid @event) => _mails.Add(@event.Email + ": bilety " + @event.BookingId);

    public IReadOnlyList<string> Mails() => _mails.ToList();
}
