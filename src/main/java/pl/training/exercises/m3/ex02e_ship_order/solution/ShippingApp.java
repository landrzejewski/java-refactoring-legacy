package pl.training.exercises.m3.ex02e_ship_order.solution;

import pl.training.exercises.m3.ex02e_ship_order.CourierHttp;
import pl.training.exercises.m3.ex02e_ship_order.Shipping;
import pl.training.exercises.m3.ex02e_ship_order.solution.courier.DpdApiClient;
import pl.training.exercises.m3.ex02e_ship_order.solution.shipping.ShipOrder;

/** Złożenie aplikacji: jedyne miejsce, które zna obie strony. Punkt wejścia używany przez testy. */
public final class ShippingApp {

    private ShippingApp() {
    }

    public static Shipping create(CourierHttp http) {
        return new ShipOrder(new DpdApiClient(http));
    }
}
