namespace Training.Workshop.M9.S05DomainEvents.Step3.Sales;

/// <summary>
/// Zdarzenie domenowe: fakt z przeszłości, opisany językiem sprzedaży. Zawiera wszystko, czego potrzebują
/// odbiorcy, więc nikt nie musi wracać do SalesModule z pytaniami.
/// </summary>
public sealed record TicketsPaid(string BookingId, string Email, int Amount);
