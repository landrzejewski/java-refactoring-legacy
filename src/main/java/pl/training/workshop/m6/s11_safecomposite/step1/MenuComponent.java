package pl.training.workshop.m6.s11_safecomposite.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: Safe Composite (kompozyt bezpieczny) - komponent ma tylko operacje wspólne.
 *
 * <p>Ruch: Push Down Method (Fowler; w IntelliJ Refactor | Push Members Down). Metody
 * {@code add} i {@code children} zeszły stąd do {@link Combo}. Zniknęło bazowe {@code add}
 * rzucające wyjątek i bazowe {@code children} zwracające pustą listę.
 *
 * <p>Bez zmian: opis i cena każdego zestawu (pilnuje tego {@code S11EquivalenceTest}).
 * {@code describe()} opisuje tu tylko sam węzeł ("nazwa cena"), a dzieci dopisuje
 * {@link Combo}, bo tylko on je zna.
 *
 * <p>Koszt: klient, który chce dodać element, musi mieć w ręku zmienną typu {@code Combo},
 * a nie {@code MenuComponent}. Następny krok pokazuje, że gdy drzewo powstaje raz,
 * {@code add} nie jest potrzebne w ogóle.
 */
public abstract class MenuComponent {
    public abstract String name();

    public abstract Money price();

    public String describe() {
        return name() + " " + price();
    }
}
