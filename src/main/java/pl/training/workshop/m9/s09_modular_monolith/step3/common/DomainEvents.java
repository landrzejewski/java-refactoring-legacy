package pl.training.workshop.m9.s09_modular_monolith.step3.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Najprostsza szyna zdarzeń w procesie: synchroniczna, w tym samym wątku i w tej samej transakcji.
 * Wydawca nie zna odbiorców - to odwraca zależność i usuwa cykl (slajd 9.8). Nie usuwa za to sprzężenia
 * czasowego: wyjątek odbiorcy przerywa operację wydawcy. Skrzynkę nadawczą pokazuje scena m9/s08.
 *
 * <p>Infrastruktura, bez reguł biznesowych - dlatego może leżeć we wspólnym pakiecie.
 */
public final class DomainEvents {
    private final Map<Class<?>, List<Consumer<Object>>> subscribers = new LinkedHashMap<>();

    public <E> void subscribe(Class<E> type, Consumer<? super E> subscriber) {
        subscribers.computeIfAbsent(type, key -> new ArrayList<>()).add(event -> subscriber.accept(type.cast(event)));
    }

    public void publish(Object event) {
        subscribers.getOrDefault(event.getClass(), List.of()).forEach(subscriber -> subscriber.accept(event));
    }
}
