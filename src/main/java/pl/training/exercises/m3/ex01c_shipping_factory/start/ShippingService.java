package pl.training.exercises.m3.ex01c_shipping_factory.start;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex01c_shipping_factory.CourierApi;
import pl.training.exercises.m3.ex01c_shipping_factory.Shipments;

/** Wysyłka. Strategię wybiera fabryka według konfiguracji - choć strategia jest jedna. */
public final class ShippingService implements Shipments {
    private final ShippingStrategy strategy;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingService(CourierApi courier) {
        this.strategy = ShippingStrategyFactory.create(ShippingConfig.STRATEGY, courier);
    }

    @Override
    public String ship(String orderId, String address, BigDecimal weightKg) {
        return strategy.ship(orderId, address, weightKg);
    }
}
