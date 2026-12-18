package pl.training.workshop.m8.s01b_strangler_fig;

/**
 * Reguła kierowania ruchem: operacja trafia do wskazanej obsługi. Każda reguła ma właściciela i warunek,
 * po którego spełnieniu stara obsługa tej operacji zostanie usunięta (slajd 8.1, „Przebieg i ograniczenia
 * figowca dusiciela”).
 */
public record Route(String operation, String handler, String owner, String removeWhen) {

    public Route to(String newHandler) {
        return new Route(operation, newHandler, owner, removeWhen);
    }
}
