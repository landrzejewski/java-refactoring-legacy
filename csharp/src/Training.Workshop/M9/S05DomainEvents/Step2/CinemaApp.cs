using Training.Workshop.M9.S05DomainEvents.Step2.Events;
using Training.Workshop.M9.S05DomainEvents.Step2.Loyalty;
using Training.Workshop.M9.S05DomainEvents.Step2.Notifications;
using Training.Workshop.M9.S05DomainEvents.Step2.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Step2;

/// <summary>
/// Krok 2 (celowa zmiana zachowania): zdarzenia trafiają do skrzynki nadawczej, a odbiorcy dostają je później.
/// Awaria programu lojalnościowego nie psuje już płatności. Ceną są punkty widoczne z opóźnieniem.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly LoyaltyModule _loyalty;
    private readonly NotificationsModule _notifications = new();
    private readonly SalesModule _sales;
    private readonly OutboxRelay _relay;

    public CinemaApp(Faults faults)
    {
        _loyalty = new LoyaltyModule(faults);
        var events = new EventBus<TicketsPaid>();
        events.Subscribe(_loyalty.On);
        events.Subscribe(_notifications.On);
        var outbox = new Outbox();
        _sales = new SalesModule(outbox);
        _relay = new OutboxRelay(outbox, events, faults);
    }

    public string Book(string email, int amount) => _sales.Book(email, amount);

    public string Pay(string bookingId) => _sales.Pay(bookingId);

    public void DeliverEvents() => _relay.Run();

    public string Status(string bookingId) => _sales.Status(bookingId);

    public int Points(string email) => _loyalty.Points(email);

    public IReadOnlyList<string> Mails() => _notifications.Mails();

    public IReadOnlyList<string> CardCharges() => _sales.CardCharges();
}
