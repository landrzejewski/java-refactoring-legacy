package pl.training.exercises.m7.ex11_shipping_flags.solution;

import pl.training.exercises.m7.ex11_shipping_flags.Order;
import pl.training.exercises.m7.ex11_shipping_flags.Shipment;

/** Odbiór zwrotu od klienta: zawsze zwykła przesyłka bez ubezpieczenia. Nie zmieniaj sygnatur. */
public class ReturnPickup {
    private final ShippingService shipping;

    public ReturnPickup(ShippingService shipping) {
        this.shipping = shipping;
    }

    public Shipment schedule(Order order) {
        return shipping.ship(order, ShippingSpeed.STANDARD, false);
    }
}
