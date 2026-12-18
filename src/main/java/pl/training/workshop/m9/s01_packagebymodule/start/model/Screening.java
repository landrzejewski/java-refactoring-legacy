package pl.training.workshop.m9.s01_packagebymodule.start.model;

import pl.training.workshop.shared.Money;

/**
 * Seans z ceną i liczbą wolnych miejsc. Jest publiczny i niezmienny, ale metodę {@code withFreeSeats} może
 * wywołać każdy, więc o tym, ile miejsc zostało, decyduje ten, kto akurat ma repozytorium.
 */
public record Screening(String id, String title, Money price, int freeSeats) {
    public Screening withFreeSeats(int seats) {
        return new Screening(id, title, price, seats);
    }
}
