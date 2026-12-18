package pl.training.workshop.m3.s05_kiss.step1;

import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import pl.training.workshop.m3.s05_kiss.Hall;

/**
 * Krok 1: Replace Parameter with Explicit Methods. Zamiast napisu "all"/"vip" i refleksji są dwie
 * jawne metody: {@link #freeSeats} i {@link #freeVipSeats}. Wspólne liczenie trafiło do
 * {@link #countFree}.
 * <p>Co zniknęło: metoda {@code free}, refleksja, obsługa {@code ReflectiveOperationException} i
 * wszystkie {@code @SuppressWarnings}. Kompilator i IDE znów widzą przepływ, literówka w nazwie
 * metody nie przejdzie kompilacji.
 * <p>Co zostało na krok 2: wyrażenie regularne i strumień indeksów. Działają, ale są trudniejsze, niż
 * wymaga zadanie "policz kropki".
 */
public final class SeatCounter {
    private static final Pattern FREE = Pattern.compile("(?<seat>\\.)");

    public String summary(Hall hall) {
        return "wolne: " + freeSeats(hall) + ", wolne VIP: " + freeVipSeats(hall);
    }

    private long freeSeats(Hall hall) {
        return countFree(hall.rows().stream());
    }

    private long freeVipSeats(Hall hall) {
        return countFree(IntStream.rangeClosed(1, hall.rows().size())
                .filter(n -> n >= hall.vipFromRow())
                .mapToObj(n -> hall.rows().get(n - 1)));
    }

    private long countFree(Stream<String> rows) {
        return rows.flatMap(row -> FREE.matcher(row).results().map(m -> m.group("seat"))).count();
    }
}
