package pl.training.workshop.m6.s06_builder.start;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Start - korzeń drzewa repertuaru: dzień z listą sal.
 *
 * <p>Węzeł jest mutowalny: każdy, kto ma referencję, może wywołać {@link #add(Hall)}
 * także po tym, jak repertuar został już wydrukowany albo przekazany dalej. Klasa nie
 * pilnuje żadnych reguł budowy (np. czy nazwy sal się nie powtarzają) - całą wiedzę o tym,
 * jak złożyć poprawny dzień, ma klient ({@link WeekendPlanner}).
 */
public final class DaySchedule {
    private final LocalDate date;
    private final List<Hall> halls = new ArrayList<>();

    public DaySchedule(LocalDate date) {
        this.date = date;
    }

    // Publiczne add: drzewo da się zmienić w dowolnym momencie i z dowolnego miejsca.
    public void add(Hall hall) {
        halls.add(hall);
    }

    public String render() {
        StringBuilder text = new StringBuilder()
                .append(date).append(' ').append(date.getDayOfWeek()).append('\n');
        int count = 0;
        for (Hall hall : halls) {
            text.append(hall.render());
            count += hall.size();
        }
        return text.append("Seansow: ").append(count).append('\n').toString();
    }
}
