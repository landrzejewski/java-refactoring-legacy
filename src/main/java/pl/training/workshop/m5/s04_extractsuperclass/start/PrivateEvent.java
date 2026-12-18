package pl.training.workshop.m5.s04_extractsuperclass.start;

import java.time.LocalDateTime;

/**
 * Stan wyjściowy sceny s04: wynajem sali na prywatną imprezę.
 *
 * Pola {@code hall}, {@code start}, {@code minutes} i akcesory są kopią z {@link Screening}.
 * Publiczny konstruktor i fabryka {@code rental(...)} są używane przez klientów, więc ich sygnatury
 * muszą przetrwać każdą zmianę.
 */
public final class PrivateEvent {
    private final String client;
    private final String hall;
    private final LocalDateTime start;
    private final int minutes;

    public PrivateEvent(String client, String hall, LocalDateTime start, int minutes) {
        this.client = client;
        this.hall = hall;
        this.start = start;
        this.minutes = minutes;
    }

    /** Fabryka: standardowy wynajem trwa 2 godziny. */
    public static PrivateEvent rental(String client, String hall, LocalDateTime start) {
        return new PrivateEvent(client, hall, start, 120);
    }

    public String client() {
        return client;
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
