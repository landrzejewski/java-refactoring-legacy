package pl.training.workshop.m6.s06_builder.step1;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Krok 1: klient mówi "co" zbudować, a nie "jak" połączyć węzły.
 *
 * <p>Zniknęły zmienne {@code hall1..hall3}, {@code new} i {@code add}. Warunki weekendowe
 * zostały zwykłymi {@code if} wokół wywołań buildera. Łańcuch wywołań jest jednak płaski:
 * to, do której sali trafia seans, wynika z kolejności linii, a nie z wcięcia.
 */
public final class WeekendPlanner {
    public DaySchedule plan(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        boolean weekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
        ScheduleBuilder builder = new ScheduleBuilder(date)
                .hall("Sala 1")
                .screening("Diuna", 18, 0)
                .screening("Diuna", 21, 0)
                .hall("Sala 2");
        if (weekend) {
            builder.screening("Kraina Lodu", 10, 0);
        }
        builder.screening("Amator", 17, 30)
                .hall("Sala 3 VIP");
        if (weekend) {
            builder.screening("Amator", 20, 0);
        }
        return builder.build();
    }
}
