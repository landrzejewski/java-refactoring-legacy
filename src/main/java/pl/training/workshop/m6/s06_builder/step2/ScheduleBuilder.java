package pl.training.workshop.m6.s06_builder.step2;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Krok 2: niemutowalne drzewo i builder jednorazowy.
 *
 * <p>Co się zmieniło względem kroku 1:
 * <ul>
 *   <li>builder nie trzyma już gotowych węzłów, tylko dane ({@code LinkedHashMap} zachowuje
 *       kolejność sal); rekordy {@link Hall} i {@link DaySchedule} powstają dopiero w {@link #build()};</li>
 *   <li>po {@code build()} każde wywołanie rzuca {@code IllegalStateException("builder already used")},
 *       bo wynik nie może zależeć od tego, co ktoś zrobi z builderem później;</li>
 *   <li>{@link #hall(String)} odrzuca powtórzoną nazwę sali. To <b>nowy niezmiennik</b>: start
 *       przyjmował duplikaty, więc dla błędnych danych zachowanie celowo się zmienia.</li>
 * </ul>
 *
 * <p>Co bez zmian: API buildera i klient ({@link WeekendPlanner}), wydruk repertuaru.
 * Zostaje ukryty stan {@code current} - usuwa go krok 3.
 */
public final class ScheduleBuilder {
    private final LocalDate date;
    private final Map<String, List<Screening>> halls = new LinkedHashMap<>();
    private List<Screening> current; // nadal ukryty stan "bieżąca sala"
    private boolean built;

    public ScheduleBuilder(LocalDate date) {
        this.date = date;
    }

    public ScheduleBuilder hall(String name) {
        requireNotBuilt();
        // Reguła dodana świadomie - sprawdzana od razu, w miejscu błędu klienta.
        if (halls.containsKey(name)) {
            throw new IllegalStateException("duplicate hall: " + name);
        }
        current = new ArrayList<>();
        halls.put(name, current);
        return this;
    }

    public ScheduleBuilder screening(String title, int hour, int minute) {
        requireNotBuilt();
        if (current == null) {
            throw new IllegalStateException("screening without hall");
        }
        current.add(new Screening(title, LocalTime.of(hour, minute)));
        return this;
    }

    public DaySchedule build() {
        requireNotBuilt();
        built = true;
        // Rekordy kopiują listy, więc zwrócone drzewo nie współdzieli niczego z builderem.
        List<Hall> result = new ArrayList<>();
        halls.forEach((name, screenings) -> result.add(new Hall(name, screenings)));
        return new DaySchedule(date, result);
    }

    private void requireNotBuilt() {
        if (built) {
            throw new IllegalStateException("builder already used");
        }
    }
}
