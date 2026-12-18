package pl.training.workshop.m9.s01_packagebymodule.step2.repertoire;

import pl.training.workshop.shared.Money;

/**
 * Krok 2, model opublikowany repertuaru: to, co repertuar mówi innym modułom o seansie. Tylko trzy pola
 * potrzebne do sprzedaży i żadnej metody zmieniającej stan. Wewnętrzny {@code Screening} może się zmieniać
 * niezależnie, dopóki ten rekord zostaje taki sam.
 */
public record ScreeningOffer(String title, Money price, int freeSeats) {
}
