namespace Training.Workshop.M9.S06ModularMonolith.Step4.Sales;

/// <summary>
/// Zdarzenia sprzedaży dla innych modułów. Opisują fakty i zawierają wszystkie dane potrzebne odbiorcom.
/// Prywatny konstruktor zamyka listę zdarzeń (odpowiednik <c>sealed interface</c> z Javy).
/// </summary>
public abstract record SalesEvent
{
    private SalesEvent(string bookingId, string email)
    {
        BookingId = bookingId;
        Email = email;
    }

    public string BookingId { get; }

    public string Email { get; }

    public sealed record BookingCreated(string BookingId, string Email, string Title, IReadOnlyList<string> Seats,
        double Total) : SalesEvent(BookingId, Email);

    public sealed record PaymentDeclined(string BookingId, string Email) : SalesEvent(BookingId, Email);

    public sealed record TicketsPaid(string BookingId, string Email, string? Phone, double Total, double TicketsSum)
        : SalesEvent(BookingId, Email);

    public sealed record BookingExpired(string BookingId, string Email) : SalesEvent(BookingId, Email);

    /// <param name="TicketsSum">wartość opłaconych biletów; 0, gdy rezerwacji nie opłacono</param>
    public sealed record BookingCancelled(string BookingId, string Email, double Refund, double TicketsSum)
        : SalesEvent(BookingId, Email);
}
