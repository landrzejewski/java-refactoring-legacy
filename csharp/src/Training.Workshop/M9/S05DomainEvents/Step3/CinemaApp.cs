using Training.Workshop.M9.S05DomainEvents.Step3.Events;
using Training.Workshop.M9.S05DomainEvents.Step3.Loyalty;
using Training.Workshop.M9.S05DomainEvents.Step3.Notifications;
using Training.Workshop.M9.S05DomainEvents.Step3.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Step3;

/// <summary>
/// Krok 3 (rozwiązanie): składanie modułów jest takie samo jak w kroku 2, zmieniają się odbiorcy. Loyalty
/// i Notifications pamiętają obsłużone zdarzenia, więc ponowne dostarczenie nie dolicza punktów ani maili.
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
