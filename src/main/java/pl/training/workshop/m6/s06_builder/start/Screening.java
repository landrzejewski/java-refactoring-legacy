package pl.training.workshop.m6.s06_builder.start;

import java.time.LocalTime;

/** Start - liść drzewa repertuaru: tytuł i godzina rozpoczęcia. Nie ma dzieci. */
public final class Screening {
    private final String title;
    private final LocalTime start;

    public Screening(String title, LocalTime start) {
        this.title = title;
        this.start = start;
    }

    public String render() {
        return "  " + start + " " + title + "\n";
    }
}
