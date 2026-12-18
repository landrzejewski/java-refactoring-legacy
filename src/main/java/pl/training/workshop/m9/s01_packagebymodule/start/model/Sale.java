package pl.training.workshop.m9.s01_packagebymodule.start.model;

import pl.training.workshop.shared.Money;

/**
 * Zapis sprzedaży. Leży w pakiecie {@code model} razem z seansem, choć należy do innego obszaru biznesu.
 * Musi być publiczny, bo używa go repozytorium z innego pakietu.
 */
public record Sale(String screeningId, String email, int tickets, Money total) {
}
