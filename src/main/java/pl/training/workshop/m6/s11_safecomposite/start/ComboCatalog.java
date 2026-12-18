package pl.training.workshop.m6.s11_safecomposite.start;

/**
 * Start: klient - katalog zestawów baru. Buduje drzewa zestawów krok po kroku przez {@code add}.
 *
 * <p>Wszystkie zmienne mają typ {@code MenuComponent}, bo {@code add} jest dostępne wszędzie.
 * Gdyby ktoś przez pomyłkę dodał sos do {@code new Product("Nachos", ...)}, kod by się
 * skompilował, a błąd wyszedłby dopiero przy pierwszym wywołaniu.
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
        // Typ zmiennej nie mówi, czy to węzeł - add() jest dostępne także dla liścia.
        MenuComponent combo = new Combo("Zestaw Rodzinny");
        combo.add(new Product("Popcorn XL", "24.00"));
        MenuComponent drinks = new Combo("Napoje");
        drinks.add(new Product("Cola", "9.00"));
        drinks.add(new Product("Cola", "9.00"));
        drinks.add(new Product("Woda", "7.00"));
        combo.add(drinks);
        return combo;
    }

    private MenuComponent duo() {
        MenuComponent combo = new Combo("Zestaw Duo");
        combo.add(new Product("Popcorn L", "18.00"));
        combo.add(new Product("Cola", "9.00"));
        combo.add(new Product("Cola", "9.00"));
        return combo;
    }
}
