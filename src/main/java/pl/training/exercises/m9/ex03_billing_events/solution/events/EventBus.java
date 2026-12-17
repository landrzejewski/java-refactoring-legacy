package pl.training.exercises.m9.ex03_billing_events.solution.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Najprostsza szyna zdarzeń: w tym samym procesie, odbiorcy w kolejności zapisania. Nie zna żadnej dziedziny. */
public final class EventBus<E> {

    private final List<Consumer<E>> subscribers = new ArrayList<>();

    public void subscribe(Consumer<E> subscriber) {
        subscribers.add(subscriber);
    }

    public void publish(E event) {
        subscribers.forEach(subscriber -> subscriber.accept(event));
    }
}
