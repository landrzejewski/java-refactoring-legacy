package pl.training.workshop.m9.s08_domain_events.step4.events;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Synchroniczna szyna zdarzeń: odbiorcy rejestrują się sami, a wydawca nie wie, kto słucha.
 * Dostarcza w tym samym wątku i w kolejności rejestracji - odwraca zależność, ale nie usuwa sprzężenia
 * czasowego: wyjątek odbiorcy wraca do wydawcy (slajd 9.8).
 */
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
