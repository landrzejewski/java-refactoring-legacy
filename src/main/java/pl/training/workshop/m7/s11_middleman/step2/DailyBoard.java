package pl.training.workshop.m7.s11_middleman.step2;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Klient 2: tablica seansów w holu. Korzysta z pośrednika CinemaFacade.
 *
 * Woła tylko screenings(), czyli metodę, która niczego nie dodaje do katalogu.
 * Migrujemy go jako ostatniego (krok 3), po jednym kliencie na krok.
 */
public final class DailyBoard {
    private final CinemaFacade cinema;

    public DailyBoard(CinemaFacade cinema) {
        this.cinema = Objects.requireNonNull(cinema, "cinema");
    }

    public String render() {
        return cinema.screenings().stream()
                .map(screening -> screening.id() + " " + screening.title() + " " + screening.format())
                .collect(Collectors.joining("\n"));
    }
}
