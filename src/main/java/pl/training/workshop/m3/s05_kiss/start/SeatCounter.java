package pl.training.workshop.m3.s05_kiss.start;

import java.lang.reflect.Method;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import pl.training.workshop.m3.s05_kiss.Hall;

/**
 * Start: licznik wolnych miejsc w całej sali i w strefie VIP ({@link #summary}). Działa poprawnie, ale
 * jest zbudowany ze złożoności wprowadzonej, której problem nie wymaga.
 * <p>Co tu jest sprytne: rodzaj miejsc wybiera napis ("all" albo "vip"), z którego refleksja buduje
 * nazwę metody ({@code allRows}, {@code vipRows}). Wolne miejsca liczy wyrażenie regularne z
 * nazwaną grupą, a rzędy VIP wybiera strumień indeksów.
 * <p>Dlaczego to boli: literówka w "vip" wybucha dopiero w czasie działania programu. IDE widzi
 * {@code allRows} i {@code vipRows} jako nieużywane (stąd {@code @SuppressWarnings}), więc Find
 * Usages nie pokaże przepływu, a Safe Delete mógłby je usunąć. Czytelnik musi przejść przez
 * refleksję i regex, żeby zrozumieć, że chodzi o policzenie kropek.
 * <p>Gdzie patrzeć: metoda {@code free} i dwie metody oznaczone "wołane refleksją".
 */
public final class SeatCounter {
    private static final Pattern FREE = Pattern.compile("(?<seat>\\.)");

    public String summary(Hall hall) {
        return "wolne: " + free(hall, "all") + ", wolne VIP: " + free(hall, "vip");
    }

    long free(Hall hall, String kind) {
        try {
            // nazwa metody sklejana z napisu: kompilator nie sprawdzi ani "all", ani "vip"
            Method rows = getClass().getDeclaredMethod(kind + "Rows", Hall.class);
            @SuppressWarnings("unchecked")
            Stream<String> selected = (Stream<String>) rows.invoke(this, hall);
            return selected.flatMap(row -> FREE.matcher(row).results().map(m -> m.group("seat"))).count();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("nieznany rodzaj miejsc: " + kind, e);
        }
    }

    @SuppressWarnings("unused") // wołane refleksją
    private Stream<String> allRows(Hall hall) {
        return hall.rows().stream();
    }

    @SuppressWarnings("unused") // wołane refleksją
    private Stream<String> vipRows(Hall hall) {
        return IntStream.rangeClosed(1, hall.rows().size())
                .filter(n -> n >= hall.vipFromRow())
                .mapToObj(n -> hall.rows().get(n - 1));
    }
}
