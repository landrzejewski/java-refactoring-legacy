package pl.training.workshop.m5.s15_compatibility.step1;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;

import pl.training.workshop.m5.s15_compatibility.Column;

/**
 * Krok 1 sceny s15: przygotowanie refleksji przed ruchem w hierarchii.
 *
 * Co się zmieniło: {@code getMethods()} zamiast {@code getDeclaredMethods()}. Zwraca wszystkie metody
 * publiczne, także odziedziczone, więc eksporter znajdzie kolumnę niezależnie od tego, która klasa ją
 * deklaruje. Wynik eksportu bez zmian.
 *
 * Po co: kod szukający metod po nazwie albo adnotacji zabezpieczamy przed ruchem, a nie po awarii.
 * Kompromis: {@code getMethods()} widzi tylko metody publiczne.
 */
public final class TicketExporter {
    public String export(Ticket ticket) {
        StringBuilder row = new StringBuilder(ticket.title());
        // zmienione w kroku 1: także metody publiczne odziedziczone z nadklas
        Method[] candidates = ticket.getClass().getMethods();
        Arrays.stream(candidates)
                .filter(method -> method.isAnnotationPresent(Column.class))
                .sorted(Comparator.comparing((Method m) -> m.getAnnotation(Column.class).value()))
                .forEach(method -> row.append(';')
                        .append(method.getAnnotation(Column.class).value())
                        .append('=')
                        .append(read(method, ticket)));
        return row.toString();
    }

    private static Object read(Method method, Ticket ticket) {
        try {
            return method.invoke(ticket);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException(e);
        }
    }
}
