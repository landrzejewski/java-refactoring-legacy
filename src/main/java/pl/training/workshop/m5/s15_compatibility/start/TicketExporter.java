package pl.training.workshop.m5.s15_compatibility.start;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;

import pl.training.workshop.m5.s15_compatibility.Column;

/**
 * Stan wyjściowy sceny s15: eksporter wierszy CSV.
 *
 * Co jest kruche: kolumny szuka przez {@code getDeclaredMethods()} klasy runtime, czyli tylko wśród metod
 * zadeklarowanych w samej podklasie. Działa wyłącznie dlatego, że każda podklasa sama deklaruje
 * {@code price()}. To ukryty kontrakt na typ deklarujący metody, którego kompilator nie pilnuje.
 *
 * Gdzie patrzeć: co zwróci {@code getDeclaredMethods()}, jeśli metoda z adnotacją przejdzie do nadklasy?
 */
public final class TicketExporter {
    public String export(Ticket ticket) {
        StringBuilder row = new StringBuilder(ticket.title());
        // kruche: tylko metody zadeklarowane w klasie runtime, bez odziedziczonych
        Method[] candidates = ticket.getClass().getDeclaredMethods();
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
