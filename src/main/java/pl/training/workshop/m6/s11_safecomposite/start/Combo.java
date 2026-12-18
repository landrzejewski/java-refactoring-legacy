package pl.training.workshop.m6.s11_safecomposite.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Start: kompozyt - zestaw (np. "Zestaw Rodzinny") złożony z produktów i innych zestawów.
 * Cena zestawu to suma cen elementów, liczona rekurencyjnie.
 *
 * <p>Zestaw nadpisuje {@code add} i {@code children} z {@link MenuComponent}. Tylko tutaj te
 * metody mają sens, ale ich deklaracja leży w typie wspólnym z liściem.
 */
public final class Combo extends MenuComponent {
    private final String name;
    private final List<MenuComponent> children = new ArrayList<>();

    public Combo(String name) {
        this.name = name;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Money price() {
        Money total = Money.ZERO;
        for (MenuComponent child : children) {
            total = total.plus(child.price());
        }
        return total;
    }

    @Override
    public void add(MenuComponent child) {
        children.add(child);
    }

    @Override
    public List<MenuComponent> children() {
        return List.copyOf(children);
    }
}
