package pl.training.exercises.m7.ex11_shipping_flags.solution;

import pl.training.exercises.m7.ex11_shipping_flags.Order;
import pl.training.exercises.m7.ex11_shipping_flags.Shipment;

/** Granica systemu: pola wyboru z formularza zamówienia (dostawa ekspresowa, ubezpieczenie). Nie zmieniaj sygnatur. */
public class CheckoutShipping {
    private final ShippingService shipping;

    public CheckoutShipping(ShippingService shipping) {
        this.shipping = shipping;
    }

    public Shipment shipFromForm(Order order, boolean expressChecked, boolean insuranceChecked) {
        return shipping.ship(order, ShippingSpeed.fromCheckoutForm(expressChecked), insuranceChecked);
    }
}
