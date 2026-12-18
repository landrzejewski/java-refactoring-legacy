package pl.training.exercises.m9.ex09_notifications_module.solution.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Synchroniczna szyna zdarzeń w procesie - infrastruktura bez reguł biznesowych. */
public final class DomainEvents {
    private final Map<Class<?>, List<Consumer<Object>>> subscribers = new LinkedHashMap<>();

    public <E> void subscribe(Class<E> type, Consumer<? super E> subscriber) {
        subscribers.computeIfAbsent(type, key -> new ArrayList<>()).add(event -> subscriber.accept(type.cast(event)));
    }

    public void publish(Object event) {
        subscribers.getOrDefault(event.getClass(), List.of()).forEach(subscriber -> subscriber.accept(event));
    }
}
