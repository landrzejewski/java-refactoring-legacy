using Training.Workshop.M9.S05DomainEvents.Step1.Events;
using Training.Workshop.M9.S05DomainEvents.Step1.Loyalty;
using Training.Workshop.M9.S05DomainEvents.Step1.Notifications;
using Training.Workshop.M9.S05DomainEvents.Step1.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Step1;

/// <summary>
/// Krok 1: sprzedaż publikuje zdarzenie TicketsPaid, a odbiorcy się na nie zapisują. Zależność jest odwrócona
/// i cykl znika. Zachowanie, także przy awarii, jest jeszcze takie samo jak w Start.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly LoyaltyModule _loyalty;
    private readonly NotificationsModule _notifications = new();
    private readonly SalesModule _sales;

    public CinemaApp(Faults faults)
    {
        _loyalty = new LoyaltyModule(faults);
        var events = new EventBus<TicketsPaid>();
        events.Subscribe(_loyalty.On);
        events.Subscribe(_notifications.On);
        _sales = new SalesModule(events);
    }

    public string Book(string email, int amount) => _sales.Book(email, amount);

    public string Pay(string bookingId) => _sales.Pay(bookingId);

    public void DeliverEvents()
    {
        // zdarzenia są dostarczane od razu w Pay
    }

    public string Status(string bookingId) => _sales.Status(bookingId);

    public int Points(string email) => _loyalty.Points(email);

    public IReadOnlyList<string> Mails() => _notifications.Mails();

    public IReadOnlyList<string> CardCharges() => _sales.CardCharges();
}
