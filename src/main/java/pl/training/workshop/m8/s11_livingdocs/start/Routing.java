package pl.training.workshop.m8.s11_livingdocs.start;

import java.util.List;

/**
 * Start: routing fasady Strangler Fig (scena s02) jako kod - źródło prawdy o tym, kto obsługuje
 * którą operację.
 * <p>
 * Obok leży {@code ROUTING.md} pisany ręcznie: raport przejęto miesiąc temu, anulowanie dodano
 * tydzień temu, a dokument o tym nie wie. Nic nie sygnalizuje rozbieżności - dokument po prostu
 * kłamie, a ktoś zaraz podejmie na jego podstawie decyzję. Brakuje też informacji, kto odpowiada
 * za trasę do legacy i kiedy ma ona zniknąć.
 */
public final class Routing {
    public record Route(String operation, String target) {
    }

    private Routing() {
    }

    public static List<Route> routes() {
        return List.of(
                new Route("book", "new"),
                new Route("report", "new"),
                new Route("cancel", "legacy")); // tej trasy dokument w ogóle nie zna
    }
}
