package pl.training.workshop.m8.s01b_strangler_fig;

import java.util.List;

/** Punkt przechwycenia z publicznym widokiem tabeli tras. Istnieje od step1. */
public interface RoutedApi extends ShopApi {
    List<Route> routes();

    /** Przestawia jedną trasę, np. wycofanie: {@code routeTo("placeOrder", "legacy")}. */
    void routeTo(String operation, String handler);
}
