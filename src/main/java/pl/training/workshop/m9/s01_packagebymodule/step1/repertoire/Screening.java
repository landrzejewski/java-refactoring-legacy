package pl.training.workshop.m9.s01_packagebymodule.step1.repertoire;

import pl.training.workshop.shared.Money;

/** Krok 1: przeniesione do modułu {@code repertoire} bez zmian. Publiczne, bo sprzedaż czyta je wprost. */
public record Screening(String id, String title, Money price, int freeSeats) {
    public Screening withFreeSeats(int seats) {
        return new Screening(id, title, price, seats);
    }
}
