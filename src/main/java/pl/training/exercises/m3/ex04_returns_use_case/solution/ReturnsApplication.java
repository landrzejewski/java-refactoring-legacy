package pl.training.exercises.m3.ex04_returns_use_case.solution;

import pl.training.exercises.m3.ex04_returns_use_case.CourierHttp;
import pl.training.exercises.m3.ex04_returns_use_case.Jdbc;
import pl.training.exercises.m3.ex04_returns_use_case.ReturnsEndpoint;
import pl.training.exercises.m3.ex04_returns_use_case.solution.adapter.HttpCourierPickup;
import pl.training.exercises.m3.ex04_returns_use_case.solution.adapter.JdbcReturnRepository;
import pl.training.exercises.m3.ex04_returns_use_case.solution.adapter.ReturnsServlet;
import pl.training.exercises.m3.ex04_returns_use_case.solution.core.RequestReturn;

/** Korzeń kompozycji: jedyne miejsce, które zna konkretne adaptery. Nie zmieniaj sygnatury {@code compose}. */
public final class ReturnsApplication {

    private ReturnsApplication() {
    }

    public static ReturnsEndpoint compose(Jdbc jdbc, CourierHttp courier) {
        RequestReturn requestReturn = new RequestReturn(new JdbcReturnRepository(jdbc), new HttpCourierPickup(courier));
        return new ReturnsServlet(requestReturn);
    }
}
