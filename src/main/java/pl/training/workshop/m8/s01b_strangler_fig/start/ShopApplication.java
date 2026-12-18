package pl.training.workshop.m8.s01b_strangler_fig.start;

import pl.training.workshop.m8.s01b_strangler_fig.ShopApi;
import pl.training.workshop.m8.s01b_strangler_fig.ShopDatabase;

/** Składanie aplikacji. Start: klienci rozmawiają bezpośrednio ze starym systemem. */
public final class ShopApplication {
    private ShopApplication() {
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static ShopApi api(ShopDatabase db) {
        return new LegacyShopApi(db);
    }
}
