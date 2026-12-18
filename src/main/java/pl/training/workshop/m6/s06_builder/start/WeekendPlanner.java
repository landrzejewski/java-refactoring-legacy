package pl.training.workshop.m6.s06_builder.start;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Start: klient buduje drzewo dzień - sala - seans ręcznie.
 *
 * <p>Co jest nie tak:
 * <ul>
 *   <li>klient zna wszystkie klasy węzłów i kolejność ich łączenia (new, add, add do rodzica);</li>
 *   <li>pominięcie jednego {@code day.add(hallN)} daje poprawny kod i niekompletny repertuar,
 *       a błąd widać dopiero na wydruku;</li>
 *   <li>wszystkie instrukcje są na jednym poziomie wcięcia, więc kształt drzewa trzeba
 *       odtwarzać z nazw zmiennych {@code hall1..hall3};</li>
 *   <li>zwrócone drzewo nadal można zmieniać przez {@code add}.</li>
 * </ul>
 * Zanim cokolwiek zmienisz, ustal, co jest obserwowalne: wynik {@code render()} dla soboty
 * i dla piątku (pusta sala VIP). Pilnuje tego {@code S06EquivalenceTest}.
 */
public final class WeekendPlanner {
    public DaySchedule plan(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        boolean weekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
        DaySchedule day = new DaySchedule(date);
        // Ten sam wzorzec trzy razy: utwórz salę, dodaj seanse, pamiętaj o day.add(...).
        Hall hall1 = new Hall("Sala 1");
        hall1.add(new Screening("Diuna", LocalTime.of(18, 0)));
        hall1.add(new Screening("Diuna", LocalTime.of(21, 0)));
        day.add(hall1);
        Hall hall2 = new Hall("Sala 2");
        if (weekend) {
            hall2.add(new Screening("Kraina Lodu", LocalTime.of(10, 0)));
        }
        hall2.add(new Screening("Amator", LocalTime.of(17, 30)));
        day.add(hall2);
        Hall hall3 = new Hall("Sala 3 VIP");
        if (weekend) {
            hall3.add(new Screening("Amator", LocalTime.of(20, 0)));
        }
        day.add(hall3); // bez tej linii sala VIP zniknęłaby z repertuaru bez żadnego błędu
        return day;
    }
}
