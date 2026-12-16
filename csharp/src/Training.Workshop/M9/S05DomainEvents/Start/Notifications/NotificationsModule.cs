namespace Training.Workshop.M9.S05DomainEvents.Start.Notifications;

public sealed class NotificationsModule
{
    private readonly List<string> _mails = [];

    public void TicketsPaid(string email, string bookingId) => _mails.Add(email + ": bilety " + bookingId);

    public IReadOnlyList<string> Mails() => _mails.ToList();
}
