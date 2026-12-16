package pl.training.workshop.m9.s05_domainevents.step3.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Najprostsza szyna zdarzeń: w tym samym procesie i wątku, w kolejności zapisania odbiorców. */
public final class EventBus<E> {
    private final List<Consumer<E>> subscribers = new ArrayList<>();

    public void subscribe(Consumer<E> subscriber) {
        subscribers.add(subscriber);
    }

    public void publish(E event) {
        subscribers.forEach(subscriber -> subscriber.accept(event));
    }
}
