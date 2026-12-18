package pl.training.exercises.m8.ex01b_returns_api.solution;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m8.ex01b_returns_api.ReturnRoute;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsApi;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsDatabase;

/** Składanie aplikacji: punkt przechwycenia, rejestrowanie i status w nowej obsłudze, zwrot pieniędzy w starej. */
public final class ReturnsApplication {
    private static final String OWNER = "zespół Zwroty";

    private ReturnsApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static ReturnsApi api(ReturnsDatabase db, Clock clock) {
        return new ReturnsRouter(
                Map.of("legacy", new ReturnsDesk(db, clock), "returns-v2", new ReturnsV2Api(db, clock)),
                List.of(new ReturnRoute("registerReturn", "returns-v2", OWNER,
                                "zamknięcie miesiąca bez wycofania trasy"),
                        new ReturnRoute("returnStatus", "returns-v2", OWNER,
                                "zamknięcie miesiąca bez wycofania trasy"),
                        new ReturnRoute("refundReturn", "legacy", OWNER,
                                "przejęcie przez returns-v2 po integracji z bramką zwrotów")));
    }
}
