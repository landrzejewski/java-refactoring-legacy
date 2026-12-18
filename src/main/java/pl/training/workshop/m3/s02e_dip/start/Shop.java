package pl.training.workshop.m3.s02e_dip.start;

import pl.training.workshop.m3.s02e_dip.HttpTransport;
import pl.training.workshop.m3.s02e_dip.Orders;
import pl.training.workshop.m3.s02e_dip.start.ordering.PlaceOrder;

/** Złożenie aplikacji (poza modułami). Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
public final class Shop {

    private Shop() {
    }

    public static Orders create(HttpTransport http) {
        return new PlaceOrder(http);
    }
}
