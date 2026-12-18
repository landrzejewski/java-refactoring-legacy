package pl.training.workshop.m9.s05_domainevents.step1.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Najprostsza szyna zdarzeń: w tym samym procesie i wątku, w kolejności zapisania odbiorców. Wyjątek odbiorcy
 * przerywa publikację i wraca do nadawcy, więc szyna odwraca zależność, ale nie usuwa sprzężenia czasowego.
 */
public final class EventBus<E> {
    private final List<Consumer<E>> subscribers = new ArrayList<>();

    public void subscribe(Consumer<E> subscriber) {
        subscribers.add(subscriber);
    }

    public void publish(E event) {
        subscribers.forEach(subscriber -> subscriber.accept(event));
    }
}
