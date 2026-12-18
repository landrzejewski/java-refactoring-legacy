package pl.training.workshop.m6.s11_safecomposite.step1;

/**
 * Krok 1: klient po Push Down Method. Tam, gdzie dodaje dzieci, zmienna ma typ {@code Combo}
 * zamiast {@code MenuComponent} - inaczej kod się nie skompiluje.
 *
 * <p>Metoda {@code find} nadal zwraca {@code MenuComponent}: kto tylko czyta cenę i opis, nie
 * musi wiedzieć, czy dostał zestaw, czy produkt. Rzutowanie {@code (Combo) find(...)} w kliencie
 * byłoby powrotem do problemu: klient znów sam rozróżniałby rodzaje węzłów.
 */
public final class ComboCatalog {
    public MenuComponent find(String code) {
        return switch (code) {
            case "family" -> family();
            case "duo" -> duo();
            case "nachos" -> new Product("Nachos", "14.00");
            default -> throw new IllegalArgumentException("unknown combo: " + code);
        };
    }

    private MenuComponent family() {
        // Zmienione w tym kroku: typ Combo zamiast MenuComponent, bo add() jest już tylko w Combo.
        Combo combo = new Combo("Zestaw Rodzinny");
        combo.add(new Product("Popcorn XL", "24.00"));
        Combo drinks = new Combo("Napoje");
        drinks.add(new Product("Cola", "9.00"));
        drinks.add(new Product("Cola", "9.00"));
        drinks.add(new Product("Woda", "7.00"));
        combo.add(drinks);
        return combo;
    }

    private MenuComponent duo() {
        Combo combo = new Combo("Zestaw Duo");
        combo.add(new Product("Popcorn L", "18.00"));
        combo.add(new Product("Cola", "9.00"));
        combo.add(new Product("Cola", "9.00"));
        return combo;
    }
}
