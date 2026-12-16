namespace Training.Workshop.M9.S05DomainEvents.Step1.Events;

/// <summary>Najprostsza szyna zdarzeń: w tym samym procesie i wątku, w kolejności zapisania odbiorców.</summary>
public sealed class EventBus<TEvent>
{
    private readonly List<Action<TEvent>> _subscribers = [];

    public void Subscribe(Action<TEvent> subscriber) => _subscribers.Add(subscriber);

    public void Publish(TEvent @event) => _subscribers.ForEach(subscriber => subscriber(@event));
}
