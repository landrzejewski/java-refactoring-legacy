package pl.training.workshop.m6.s10_implicittree.step1;

import pl.training.workshop.shared.Money;

/** Krok 1: Liść (Leaf) - produkt baru z ceną. Nie ma elementów podrzędnych. */
public record Product(String name, Money price) implements MenuItem {
    @Override
    public void render(int depth, StringBuilder text) {
        text.append("  ".repeat(depth)).append(name).append(' ').append(price).append('\n');
    }
}
