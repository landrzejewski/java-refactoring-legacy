package pl.training.exercises.m3.ex01c_shipping_factory.start;

import pl.training.exercises.m3.ex01c_shipping_factory.CourierApi;

/** Jedyna strategia wysyłki. */
final class CourierShipping extends AbstractShippingStrategy {
    private final CourierApi courier;

    CourierShipping(CourierApi courier) {
        this.courier = courier;
    }

    @Override
    protected String doShip(String orderId, String address) {
        return "SHIPPED " + orderId + " tracking " + courier.bookPickup(orderId, address);
    }
}
