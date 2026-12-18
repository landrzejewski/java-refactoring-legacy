package pl.training.workshop.m6.s06_builder.step2;

import java.time.LocalTime;

/** Krok 2: liść jako rekord - te same dane i ten sam wydruk co klasa z kroku 1. */
public record Screening(String title, LocalTime start) {
    public String render() {
        return "  " + start + " " + title + "\n";
    }
}
