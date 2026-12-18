package pl.training.exercises.m3.ex01c_shipping_factory.start;

import pl.training.exercises.m3.ex01c_shipping_factory.CourierApi;

/** Fabryka z jednym wywołaniem konstruktora. Gałąź default nigdy się nie wykonała. */
final class ShippingStrategyFactory {

    private ShippingStrategyFactory() {
    }

    static ShippingStrategy create(String type, CourierApi courier) {
        switch (type) {
            case "courier":
                return new CourierShipping(courier);
            default:
                throw new IllegalStateException("unknown shipping strategy: " + type);
        }
    }
}
