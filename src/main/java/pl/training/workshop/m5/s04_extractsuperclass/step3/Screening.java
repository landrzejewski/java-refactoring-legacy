package pl.training.workshop.m5.s04_extractsuperclass.step3;

import java.time.LocalDateTime;

/**
 * Krok 3 sceny s04: seans podaje swoją nazwę do opisu kolizji (tytuł filmu).
 */
public final class Screening extends HallBooking {
    private final String title;

    public Screening(String title, String hall, LocalDateTime start, int minutes) {
        super(hall, start, minutes);
        this.title = title;
    }

    public String title() {
        return title;
    }

    @Override
    public String name() {
        return title;
    }
}
