namespace Training.Workshop.M9.S05DomainEvents.Step2.Sales;

/// <summary>
/// Skrzynka nadawcza: tabela w tej samej bazie co rezerwacje. Wpis powstaje w tej samej transakcji,
/// co zmiana statusu, więc nie da się zapisać jednego bez drugiego.
/// </summary>
public sealed class Outbox
{
    private readonly List<TicketsPaid> _pending = [];

    internal void Add(TicketsPaid @event) => _pending.Add(@event);

    /// <summary>Najstarsze niedostarczone zdarzenie albo null.</summary>
    public TicketsPaid? Next() => _pending.FirstOrDefault();

    public void MarkDelivered(TicketsPaid @event) => _pending.Remove(@event);
}
