package pl.training.workshop.m6.s11_safecomposite.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: niezmienny Kompozyt - forma Java 25: {@code sealed interface} i rekordy.
 *
 * <p>Ruch: Remove Setting Method (Fowler) w wersji dla kolekcji - dzieci przychodzą
 * w konstruktorze {@link Combo}, więc metoda {@code add} przestaje być potrzebna. Przy okazji
 * klasy stają się rekordami, czyli obiektami wartości (Change Reference to Value).
 *
 * <p>Komponent ma tylko operacje wspólne dla liścia i węzła. {@code sealed ... permits}
 * zamyka listę rodzajów węzłów, więc {@code switch} po {@code MenuComponent} może być
 * sprawdzony przez kompilator pod kątem kompletności.
 *
 * <p>Bez zmian: opis i cena wszystkich zestawów. Dylemat "przezroczysty czy bezpieczny"
 * znika, bo nikt nie dodaje dzieci po zbudowaniu drzewa.
 */
public sealed interface MenuComponent permits Product, Combo {
    String name();

    Money price();

    String describe();
}
