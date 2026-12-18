package pl.training.workshop.m6.s06_builder.step1;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Krok 1: Encapsulate Composite with Builder, wersja klasyczna z "bieżącym węzłem".
 *
 * <p>Co się zmieniło: tworzenie i łączenie węzłów ({@code new Hall}, {@code new Screening},
 * {@code day.add}, {@code hall.add}) przeniesiono z {@link WeekendPlanner} do buildera.
 * {@link #hall(String)} tworzy salę, od razu dodaje ją do dnia i zapamiętuje jako bieżącą,
 * więc nie da się już "zgubić" sali. {@link #screening} dodaje seans do bieżącej sali.
 *
 * <p>Co bez zmian: węzły drzewa i wynik {@code render()} (test równoważności zielony).
 *
 * <p>Koszt: ukryty stan {@code current} - znaczenie wywołania {@code screening} zależy od
 * tego, które {@code hall} wywołano wcześniej. Seans przed pierwszą salą to błąd czasu
 * działania. Do tego {@link #build()} zwraca żywe drzewo, a builder dalej może je zmieniać.
 * Oba problemy rozwiązują następne kroki.
 */
public final class ScheduleBuilder {
    private final DaySchedule day;
    private Hall current; // ukryty stan: do której sali trafi następny seans

    public ScheduleBuilder(LocalDate date) {
        this.day = new DaySchedule(date);
    }

    public ScheduleBuilder hall(String name) {
        current = new Hall(name);
        day.add(current);
        return this;
    }

    public ScheduleBuilder screening(String title, int hour, int minute) {
        // Nowa, jawna reguła budowy: w start taki błąd był niemożliwy do popełnienia,
        // bo klient sam trzymał referencje do sal.
        if (current == null) {
            throw new IllegalStateException("screening without hall");
        }
        current.add(new Screening(title, LocalTime.of(hour, minute)));
        return this;
    }

    public DaySchedule build() {
        // Pułapka: zwracamy wewnętrzny obiekt. Kolejne hall/screening po build()
        // zmienią drzewo, które klient już dostał.
        return day;
    }
}
