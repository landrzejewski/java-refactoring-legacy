package pl.training.workshop.m9.s01_packagebymodule.step3.repertoire;

import pl.training.workshop.shared.Money;

/**
 * Model opublikowany repertuaru: jedyny opis seansu, jaki widzą inne moduły. Musi zostać publiczny,
 * bo zwraca go {@code Repertoire.offer}.
 */
public record ScreeningOffer(String title, Money price, int freeSeats) {
}
