package pl.training.workshop.m5.s04_extractsuperclass.start;

import java.time.LocalDateTime;

/**
 * Stan wyjściowy sceny s04: seans filmu w sali.
 *
 * Co jest nie tak: seans ma salę, początek, czas trwania i koniec. {@link PrivateEvent} ma dokładnie
 * te same pojęcia, skopiowane, ale obie klasy nie mają wspólnego typu.
 *
 * Dlaczego to boli: kod, który pyta o zajętość sali, musi osobno obsłużyć seans i wynajem. Każda
 * zmiana reguły czasu (np. przerwa na sprzątanie) to kilka miejsc do poprawy.
 *
 * Gdzie patrzeć: czy seans i wynajem to warianty jednego pojęcia z dziedziny kina? Jeśli tak,
 * jak to pojęcie powinno się nazywać?
 */
public final class Screening {
    private final String title;
    private final String hall;
    private final LocalDateTime start;
    private final int minutes;

    public Screening(String title, String hall, LocalDateTime start, int minutes) {
        this.title = title;
        this.hall = hall;
        this.start = start;
        this.minutes = minutes;
    }

    public String title() {
        return title;
    }

    public String hall() {
        return hall;
    }

    public LocalDateTime start() {
        return start;
    }

    public LocalDateTime end() {
        return start.plusMinutes(minutes);
    }
}
