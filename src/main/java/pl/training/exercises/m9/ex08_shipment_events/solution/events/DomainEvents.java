package pl.training.exercises.m9.ex08_shipment_events.solution.events;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Szyna zdarzeń w procesie: odbiorcy rejestrują się sami, wydawca ich nie zna. */
public class DomainEvents {
    private final Map<Class<?>, List<Consumer<Object>>> subscribers = new LinkedHashMap<>();

    public <E> void subscribe(Class<E> type, Consumer<? super E> handler) {
        subscribers.computeIfAbsent(type, key -> new ArrayList<>()).add(event -> handler.accept(type.cast(event)));
    }

    public void publish(Object event) {
        for (Consumer<Object> handler : subscribers.getOrDefault(event.getClass(), List.of())) {
            handler.accept(event);
        }
    }
}
