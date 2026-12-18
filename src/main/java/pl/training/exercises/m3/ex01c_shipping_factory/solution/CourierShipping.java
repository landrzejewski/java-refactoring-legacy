package pl.training.exercises.m3.ex01c_shipping_factory.solution;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex01c_shipping_factory.CourierApi;

/** Wysyłka kurierem: walidacja wagi i zamówienie odbioru w jednej klasie, bez hierarchii na zapas. */
final class CourierShipping {
    private static final BigDecimal MAX_KG = new BigDecimal("30");

    private final CourierApi courier;

    CourierShipping(CourierApi courier) {
        this.courier = courier;
    }

    String ship(String orderId, String address, BigDecimal weightKg) {
        if (weightKg.compareTo(MAX_KG) > 0) {
            throw new IllegalArgumentException("parcel too heavy: " + weightKg + " kg");
        }
        return "SHIPPED " + orderId + " tracking " + courier.bookPickup(orderId, address);
    }
}
