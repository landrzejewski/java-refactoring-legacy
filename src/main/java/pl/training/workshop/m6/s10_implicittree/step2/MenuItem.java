package pl.training.workshop.m6.s10_implicittree.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: bez zmian - Komponent (Component) jawnego Kompozytu - produkt (liść) albo zestaw (kompozyt).
 *
 * <p>{@code sealed}: innych rodzajów pozycji nie ma, a kompilator to wie. Klient woła
 * {@code price()} albo {@code render(...)} na korzeniu i nie musi wiedzieć, jak głęboko
 * sięga drzewo.
 */
public sealed interface MenuItem permits Product, Combo {
    String name();

    Money price();

    void render(int depth, StringBuilder text);
}
