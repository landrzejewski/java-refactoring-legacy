package pl.training.exercises.m3.ex04_returns_use_case.start;

import pl.training.exercises.m3.ex04_returns_use_case.CourierHttp;
import pl.training.exercises.m3.ex04_returns_use_case.Jdbc;
import pl.training.exercises.m3.ex04_returns_use_case.ReturnsEndpoint;
import pl.training.exercises.m3.ex04_returns_use_case.start.web.ReturnsServlet;

/** Start aplikacji. Punkt wejścia używany przez testy - nie zmieniaj sygnatury {@code compose}. */
public final class ReturnsApplication {

    private ReturnsApplication() {
    }

    public static ReturnsEndpoint compose(Jdbc jdbc, CourierHttp courier) {
        return new ReturnsServlet(jdbc, courier);
    }
}
