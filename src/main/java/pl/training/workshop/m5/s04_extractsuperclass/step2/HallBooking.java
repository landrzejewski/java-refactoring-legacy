package pl.training.workshop.m5.s04_extractsuperclass.step2;

import java.time.LocalDateTime;

/**
 * Krok 2 sceny s04: bez zmian. Nadklasa ma teraz dwóch potomków.
 */
public abstract class HallBooking {
    private final String hall;
    private final LocalDateTime start;
    private final int minutes;

    protected HallBooking(String hall, LocalDateTime start, int minutes) {
        this.hall = hall;
        this.start = start;
        this.minutes = minutes;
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
