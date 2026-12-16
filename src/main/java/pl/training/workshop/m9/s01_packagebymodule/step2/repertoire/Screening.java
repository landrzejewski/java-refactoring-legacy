package pl.training.workshop.m9.s01_packagebymodule.step2.repertoire;

import pl.training.workshop.shared.Money;

public record Screening(String id, String title, Money price, int freeSeats) {
    public Screening withFreeSeats(int seats) {
        return new Screening(id, title, price, seats);
    }
}
