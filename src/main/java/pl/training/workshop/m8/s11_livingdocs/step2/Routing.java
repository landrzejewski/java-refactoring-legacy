package pl.training.workshop.m8.s11_livingdocs.step2;

import java.util.List;

/**
 * Krok 2: każda trasa ma właściciela i kryterium usunięcia (Change Signature rekordu {@code Route}).
 * <p>
 * Element przejściowy bez właściciela i warunku usunięcia staje się nowym legacy. Warunek ma
 * tylko {@code cancel}, bo tylko ta trasa prowadzi jeszcze do starego systemu. Co bez zmian:
 * sam routing (kto obsługuje którą operację).
 */
public final class Routing {
    public record Route(String operation, String target, String owner, String removeWhen) {
    }

    private Routing() {
    }

    public static List<Route> routes() {
        return List.of(
                new Route("book", "new", "zespol Sprzedaz", "-"),
                new Route("report", "new", "zespol Raporty", "-"),
                new Route("cancel", "legacy", "zespol Sprzedaz", // trasa przejściowa: właściciel i warunek
                        "CancelModule w trybie CANDIDATE przez 14 dni"));
    }
}
