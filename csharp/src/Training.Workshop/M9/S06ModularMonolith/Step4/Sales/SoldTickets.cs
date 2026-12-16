namespace Training.Workshop.M9.S06ModularMonolith.Step4.Sales;

/// <summary>Opublikowany odczyt sprzedaży: opłacona albo wykorzystana rezerwacja, widziana oczami raportów.</summary>
public sealed record SoldTickets(string ScreeningId, int Tickets, double TicketsSum, double Total);
