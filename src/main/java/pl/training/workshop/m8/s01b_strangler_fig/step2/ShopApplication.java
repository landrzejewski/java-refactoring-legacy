package pl.training.workshop.m8.s01b_strangler_fig.step2;

import java.util.List;
import java.util.Map;

import pl.training.workshop.m8.s01b_strangler_fig.Route;
import pl.training.workshop.m8.s01b_strangler_fig.ShopApi;
import pl.training.workshop.m8.s01b_strangler_fig.ShopDatabase;

/**
 * Składanie aplikacji. Krok 2: składanie zamówień przejmuje {@link OrdersV2Api}. Powrót do starej obsługi
 * to przestawienie jednej trasy.
 */
public final class ShopApplication {
    private static final String OWNER = "zespół Zamówienia";
    private static final String REMOVE_WHEN = "operacja obsługiwana przez orders-v2 od 2 tygodni bez wycofania";

    private ShopApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static ShopApi api(ShopDatabase db) {
        ShopApi legacy = new LegacyShopApi(db);
        ShopApi ordersV2 = new OrdersV2Api(db);
        return new ShopApiRouter(Map.of("legacy", legacy, "orders-v2", ordersV2), List.of(
                new Route("placeOrder", "orders-v2", OWNER, REMOVE_WHEN),
                new Route("orderStatus", "legacy", OWNER, REMOVE_WHEN),
                new Route("cancelOrder", "legacy", OWNER, REMOVE_WHEN)));
    }
}
