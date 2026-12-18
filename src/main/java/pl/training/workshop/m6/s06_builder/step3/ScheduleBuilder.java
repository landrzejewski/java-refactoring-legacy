package pl.training.workshop.m6.s06_builder.step3;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Krok 3: zagnieżdżony builder - zawartość sali opisuje lambda.
 *
 * <p>Co się zmieniło względem kroku 2:
 * <ul>
 *   <li>{@code hall(String)} i {@code screening(...)} na poziomie dnia zastąpiła jedna metoda
 *       {@link #hall(String, Consumer)}; seanse dodaje się do {@link HallBuilder}, który istnieje
 *       tylko w obrębie jednej sali. Ukryty stan "bieżąca sala" zniknął, a seansu bez sali nie
 *       da się już nawet zapisać (to błąd kompilacji, nie wyjątek);</li>
 *   <li>wejściem jest {@link #day(LocalDate)}, konstruktor jest prywatny.</li>
 * </ul>
 *
 * <p>Co bez zmian: jednorazowość, unikalność nazw sal, niemutowalny wynik i wydruk.
 *
 * <p>Kontrakt lambdy: jest wywoływana synchronicznie, dokładnie raz, zanim {@code hall}
 * zwróci wynik. Gdyby builder ją zapamiętał i wywołał później, zmieniłaby się kolejność
 * i wynik budowy.
 *
 * <p>Kiedy to przesada: dla małego, stałego drzewa wystarczą konstruktory rekordów
 * ({@code new DaySchedule(date, List.of(new Hall(...)))}) - kompilator pilnuje wtedy
 * wszystkich pól. Builder zarabia na siebie, gdy budowa ma warunki, wiele kroków i reguły
 * obejmujące kilka części (tu: unikalne nazwy sal).
 */
public final class ScheduleBuilder {
    private final LocalDate date;
    private final List<Hall> halls = new ArrayList<>();
    private boolean built;

    private ScheduleBuilder(LocalDate date) {
        this.date = date;
    }

    public static ScheduleBuilder day(LocalDate date) {
        return new ScheduleBuilder(date);
    }

    public ScheduleBuilder hall(String name, Consumer<HallBuilder> content) {
        requireNotBuilt();
        if (halls.stream().anyMatch(hall -> hall.name().equals(name))) {
            throw new IllegalStateException("duplicate hall: " + name);
        }
        HallBuilder hall = new HallBuilder();
        content.accept(hall); // synchronicznie i dokładnie raz
        // Hall kopiuje listę, więc HallBuilder wyniesiony poza lambdę nie zmieni gotowej sali.
        halls.add(new Hall(name, hall.screenings));
        return this;
    }

    public DaySchedule build() {
        requireNotBuilt();
        built = true;
        return new DaySchedule(date, halls);
    }

    private void requireNotBuilt() {
        if (built) {
            throw new IllegalStateException("builder already used");
        }
    }

    /** Builder jednej sali - widoczny tylko wewnątrz lambdy przekazanej do {@link ScheduleBuilder#hall}. */
    public static final class HallBuilder {
        private final List<Screening> screenings = new ArrayList<>();

        private HallBuilder() {
        }

        public HallBuilder screening(String title, int hour, int minute) {
            screenings.add(new Screening(title, LocalTime.of(hour, minute)));
            return this;
        }
    }
}
