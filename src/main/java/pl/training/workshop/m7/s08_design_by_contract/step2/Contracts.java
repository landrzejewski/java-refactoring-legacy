package pl.training.workshop.m7.s08_design_by_contract.step2;

/**
 * Kontrole kontraktu (slajd 7.8). Typ wyjątku wskazuje stronę, która zawiniła:
 * <ul>
 *   <li>{@link #require} - warunek wstępny, obowiązek klienta: {@code IllegalArgumentException};</li>
 *   <li>{@link #ensure} - warunek końcowy albo niezmiennik, obowiązek dostawcy: {@code IllegalStateException}.</li>
 * </ul>
 * Nie używamy instrukcji {@code assert}: działa tylko z opcją {@code -ea}, a w produkcji zwykle jest wyłączona.
 * Klasa jest publiczna tylko dlatego, że testy leżą w pakiecie sceny.
 */
public final class Contracts {
    private Contracts() {
    }

    /** Warunek wstępny: jego naruszenie to błąd w kodzie wywołującym. */
    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    /** Warunek końcowy albo niezmiennik: jego naruszenie to błąd w implementacji tej klasy. */
    public static void ensure(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
