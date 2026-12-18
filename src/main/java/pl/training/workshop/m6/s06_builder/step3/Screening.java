package pl.training.workshop.m6.s06_builder.step3;

import java.time.LocalTime;

/** Krok 3: bez zmian względem kroku 2 - liść jako rekord. */
public record Screening(String title, LocalTime start) {
    public String render() {
        return "  " + start + " " + title + "\n";
    }
}
