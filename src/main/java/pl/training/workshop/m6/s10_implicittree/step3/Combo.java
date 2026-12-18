package pl.training.workshop.m6.s10_implicittree.step3;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: bez zmian - Kompozyt (Composite) - zestaw, którego cena to suma cen elementów.
 *
 * <p>Niemutowalny: elementy przychodzą w konstruktorze i są kopiowane przez {@code List.copyOf},
 * więc nie ma {@code add} ani pytania o wariant przezroczysty i bezpieczny (scena s11).
 * Operacja kompozytu woła tę samą operację na każdym elemencie - to rekurencja zamiast
 * {@code instanceof}.
 */
public record Combo(String name, List<MenuItem> items) implements MenuItem {
    public Combo {
        items = List.copyOf(items);
    }

    @Override
    public Money price() {
        Money total = Money.ZERO;
        for (MenuItem item : items) {
            total = total.plus(item.price());
        }
        return total;
    }

    @Override
    public void render(int depth, StringBuilder text) {
        // price() przechodzi całe poddrzewo, tak jak w start. Kompozyt sam z siebie nie usuwa
        // tego kosztu; zmiana algorytmu to osobny krok, nie część tej refaktoryzacji.
        text.append("  ".repeat(depth)).append(name).append(' ').append(price()).append('\n');
        items.forEach(item -> item.render(depth + 1, text));
    }
}
