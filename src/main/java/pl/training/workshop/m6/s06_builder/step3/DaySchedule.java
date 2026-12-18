package pl.training.workshop.m6.s06_builder.step3;

import java.time.LocalDate;
import java.util.List;

/**
 * Krok 3: bez zmian względem kroku 2 - niemutowalny korzeń.
 *
 * <p>Lista sal jest kopiowana przez {@code List.copyOf}, więc ani builder, ani nikt inny
 * nie zmieni gotowego dnia. Konstruktor rekordu jest publiczny, ale to builder jest jedyną
 * wygodną drogą budowy. Ograniczenie widoczności konstruktorów (ostatni punkt mechaniki
 * Kerievsky'ego) pomijamy, bo w scenie nie ma innych klientów.
 */
public record DaySchedule(LocalDate date, List<Hall> halls) {
    public DaySchedule {
        halls = List.copyOf(halls);
    }

    public String render() {
        StringBuilder text = new StringBuilder()
                .append(date).append(' ').append(date.getDayOfWeek()).append('\n');
        int count = 0;
        for (Hall hall : halls) {
            text.append(hall.render());
            count += hall.screenings().size();
        }
        return text.append("Seansow: ").append(count).append('\n').toString();
    }
}
