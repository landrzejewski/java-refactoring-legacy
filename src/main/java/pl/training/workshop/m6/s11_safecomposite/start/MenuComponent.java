package pl.training.workshop.m6.s11_safecomposite.start;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Start: Transparent Composite (kompozyt przezroczysty) - wspólny typ elementów menu baru.
 *
 * <p>Role wzorca: {@code MenuComponent} to komponent (wspólny typ), {@link Product} to liść,
 * {@link Combo} to kompozyt (zestaw z elementami w środku). Operacje zarządzania dziećmi,
 * {@code add} i {@code children}, są tutaj, we wspólnym typie, więc ma je także liść.
 *
 * <p>Co boli w utrzymaniu:
 * <ul>
 *   <li>{@code nachos.add(sos)} kompiluje się bez ostrzeżenia, a kończy się
 *       {@code UnsupportedOperationException} dopiero w działaniu, np. u klienta w kasie;</li>
 *   <li>klient trzyma wszystko jako {@code MenuComponent} (patrz {@link ComboCatalog}), więc
 *       z typu zmiennej nie da się odczytać, czy wolno do niej coś dodać;</li>
 *   <li>{@code describe()} w klasie bazowej pyta o {@code children()}, czyli liść musi udawać,
 *       że ma pustą listę dzieci, żeby opis działał.</li>
 * </ul>
 * Zaletą tej postaci jest prostota klienta: każdy węzeł obsługuje się tak samo. Pytanie
 * sceny brzmi, czy ta wygoda jest warta błędu, którego kompilator nie złapie.
 */
public abstract class MenuComponent {
    public abstract String name();

    public abstract Money price();

    // Pułapka: liść dziedziczy tę metodę. Kompilator pozwala ją wywołać, błąd jest dopiero tutaj.
    public void add(MenuComponent child) {
        throw new UnsupportedOperationException("cannot add to " + name());
    }

    // Liść "udaje" pusty węzeł; prawdziwą listę ma tylko Combo.
    public List<MenuComponent> children() {
        return List.of();
    }

    public String describe() {
        String text = name() + " " + price();
        if (children().isEmpty()) {
            return text;
        }
        return text + " " + children().stream().map(MenuComponent::describe).toList();
    }
}
