package pl.training.exercises.m8.ex04_orders_loyalty_adr.solution;

import java.util.List;

import pl.training.exercises.m8.ex04_orders_loyalty_adr.ApiRoute;

/** Tabela tras API w trwającej migracji figowca dusiciela - źródło prawdy dla {@code docs/routes.md}. */
public final class Routes {
    public static final List<ApiRoute> ALL = List.of(
            new ApiRoute("placeOrder", "orders-v2", "zespół Zamówienia", "2 tygodnie bez wycofania trasy"),
            new ApiRoute("orderStatus", "orders-v2", "zespół Zamówienia", "2 tygodnie bez wycofania trasy"),
            new ApiRoute("cancelOrder", "legacy", "zespół Zamówienia", "przejęcie przez orders-v2"));

    private Routes() {
    }
}
