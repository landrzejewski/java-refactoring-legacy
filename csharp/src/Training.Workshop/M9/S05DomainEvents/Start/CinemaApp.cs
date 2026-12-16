using Training.Workshop.M9.S05DomainEvents.Start.Loyalty;
using Training.Workshop.M9.S05DomainEvents.Start.Notifications;
using Training.Workshop.M9.S05DomainEvents.Start.Sales;

namespace Training.Workshop.M9.S05DomainEvents.Start;

/// <summary>
/// Start: płatność wywołuje wprost program lojalnościowy i powiadomienia. Moduły tworzą cykl,
/// a awaria programu lojalnościowego przerywa płatność po obciążeniu karty.
/// </summary>
public sealed class CinemaApp : ICinemaApi
{
    private readonly LoyaltyModule _loyalty;
    private readonly NotificationsModule _notifications = new();
    private readonly SalesModule _sales;

    public CinemaApp(Faults faults)
    {
        _loyalty = new LoyaltyModule(faults);
        _sales = new SalesModule(_loyalty, _notifications);
        _loyalty.Connect(_sales);
    }

    public string Book(string email, int amount) => _sales.Book(email, amount);

    public string Pay(string bookingId) => _sales.Pay(bookingId);

    public void DeliverEvents()
    {
        // wszystko dzieje się od razu w Pay
    }

    public string Status(string bookingId) => _sales.Status(bookingId);

    public int Points(string email) => _loyalty.Points(email);

    public IReadOnlyList<string> Mails() => _notifications.Mails();

    public IReadOnlyList<string> CardCharges() => _sales.CardCharges();
}
