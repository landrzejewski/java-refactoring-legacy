package pl.training.workshop.m8.s01b_strangler_fig.step1;

import java.util.List;
import java.util.Map;

import pl.training.workshop.m8.s01b_strangler_fig.Route;
import pl.training.workshop.m8.s01b_strangler_fig.ShopApi;
import pl.training.workshop.m8.s01b_strangler_fig.ShopDatabase;

/**
 * Składanie aplikacji. Krok 1: klienci rozmawiają z punktem przechwycenia, który na razie kieruje cały ruch
 * do starego systemu. Zachowanie się nie zmienia.
 */
public final class ShopApplication {
    private static final String OWNER = "zespół Zamówienia";
    private static final String REMOVE_WHEN = "operacja obsługiwana przez orders-v2 od 2 tygodni bez wycofania";

    private ShopApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static ShopApi api(ShopDatabase db) {
        ShopApi legacy = new LegacyShopApi(db);
        return new ShopApiRouter(Map.of("legacy", legacy), List.of(
                new Route("placeOrder", "legacy", OWNER, REMOVE_WHEN),
                new Route("orderStatus", "legacy", OWNER, REMOVE_WHEN),
                new Route("cancelOrder", "legacy", OWNER, REMOVE_WHEN)));
    }
}
