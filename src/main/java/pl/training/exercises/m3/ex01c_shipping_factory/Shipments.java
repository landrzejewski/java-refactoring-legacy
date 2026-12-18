package pl.training.exercises.m3.ex01c_shipping_factory;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: wysyłka zamówienia. Nie zmieniaj. */
public interface Shipments {
    /**
     * @return {@code "SHIPPED <orderId> tracking <numer>"}
     * @throws IllegalArgumentException {@code "parcel too heavy: <waga> kg"} dla paczki powyżej 30 kg
     */
    String ship(String orderId, String address, BigDecimal weightKg);
}
