package pl.training.workshop.m9.s01_packagebymodule.step2.repertoire;

import pl.training.workshop.shared.Money;

/** To, co repertuar mówi innym modułom o seansie. Wewnętrzny Screening może się zmieniać niezależnie. */
public record ScreeningOffer(String title, Money price, int freeSeats) {
}
