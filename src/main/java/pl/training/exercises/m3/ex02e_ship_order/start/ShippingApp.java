package pl.training.exercises.m3.ex02e_ship_order.start;

import pl.training.exercises.m3.ex02e_ship_order.CourierHttp;
import pl.training.exercises.m3.ex02e_ship_order.Shipping;
import pl.training.exercises.m3.ex02e_ship_order.start.shipping.ShipOrder;

/** Złożenie aplikacji. Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
public final class ShippingApp {

    private ShippingApp() {
    }

    public static Shipping create(CourierHttp http) {
        return new ShipOrder(http);
    }
}
