package pl.training.exercises.m8.ex01b_returns_api.start;

import java.time.Clock;

import pl.training.exercises.m8.ex01b_returns_api.ReturnsApi;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsDatabase;

/** Składanie aplikacji. Start: klienci wołają stary dział zwrotów bezpośrednio. */
public final class ReturnsApplication {
    private ReturnsApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static ReturnsApi api(ReturnsDatabase db, Clock clock) {
        return new ReturnsDesk(db, clock);
    }
}
