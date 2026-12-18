package pl.training.exercises.m3.ex01c_shipping_factory.start;

import java.math.BigDecimal;

/** Metoda szablonowa „dla przyszłych przewoźników”: walidacja tutaj, reszta w podklasie (jedynej). */
abstract class AbstractShippingStrategy implements ShippingStrategy {
    private static final BigDecimal MAX_KG = new BigDecimal("30");

    @Override
    public final String ship(String orderId, String address, BigDecimal weightKg) {
        if (weightKg.compareTo(MAX_KG) > 0) {
            throw new IllegalArgumentException("parcel too heavy: " + weightKg + " kg");
        }
        return doShip(orderId, address);
    }

    protected abstract String doShip(String orderId, String address);
}
