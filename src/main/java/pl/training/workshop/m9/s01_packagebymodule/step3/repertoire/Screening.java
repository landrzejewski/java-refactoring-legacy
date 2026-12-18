package pl.training.workshop.m9.s01_packagebymodule.step3.repertoire;

import pl.training.workshop.shared.Money;

/** Krok 3: wnętrze repertuaru. Bez {@code public} nikt spoza pakietu nie wywoła {@code withFreeSeats}. */
record Screening(String id, String title, Money price, int freeSeats) {
    Screening withFreeSeats(int seats) {
        return new Screening(id, title, price, seats);
    }
}
