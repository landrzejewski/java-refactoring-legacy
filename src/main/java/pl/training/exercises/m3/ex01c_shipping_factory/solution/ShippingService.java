package pl.training.exercises.m3.ex01c_shipping_factory.solution;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex01c_shipping_factory.CourierApi;
import pl.training.exercises.m3.ex01c_shipping_factory.Shipments;

/** Rozwiązanie: wysyłka woła kuriera wprost. Port {@link CourierApi} zostaje - służy testom i DIP. */
public final class ShippingService implements Shipments {
    private final CourierShipping courier;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingService(CourierApi courier) {
        this.courier = new CourierShipping(courier);
    }

    @Override
    public String ship(String orderId, String address, BigDecimal weightKg) {
        return courier.ship(orderId, address, weightKg);
    }
}
