package pl.training.workshop.m6.s11_safecomposite.step2;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: kompozyt niezmienny - dzieci podane przy tworzeniu, {@code add} nie istnieje nigdzie.
 *
 * <p>Konstruktor kopiuje listę przez {@code List.copyOf}, więc ani wywołujący, ani nikt
 * później nie zmieni zawartości zestawu. Dodatkowy zysk: cykl (zestaw zawierający sam siebie)
 * jest niemożliwy, bo węzeł nie istnieje, zanim powstaną jego dzieci.
 *
 * <p>Koszt: zmiana zestawu to zbudowanie nowego obiektu. Gdy drzewo trzeba edytować w wielu
 * miejscach po zbudowaniu, lepszy jest kompozyt bezpieczny z kroku 1.
 */
public record Combo(String name, List<MenuComponent> children) implements MenuComponent {
    public Combo {
        children = List.copyOf(children); // kopia niezmienna; null w liście też jest odrzucany
    }

    public static Combo of(String name, MenuComponent... children) {
        return new Combo(name, List.of(children));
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
    public String describe() {
        String text = name + " " + price();
        if (children.isEmpty()) {
            return text;
        }
        return text + " " + children.stream().map(MenuComponent::describe).toList();
    }
}
