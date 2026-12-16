namespace Training.Workshop.M9.S05DomainEvents.Step3.Events;

/// <summary>
/// Pamięć odbiorcy: identyfikatory zdarzeń, które już obsłużył. W bazie to tabela odbiorcy
/// zapisywana w tej samej transakcji co skutek zdarzenia.
/// </summary>
public sealed class ProcessedEvents
{
    private readonly HashSet<string> _ids = [];

    public bool Contains(string eventId) => _ids.Contains(eventId);

    public void Add(string eventId) => _ids.Add(eventId);
}
