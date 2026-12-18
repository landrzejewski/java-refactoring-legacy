package pl.training.exercises.m3.ex01c_shipping_factory.start;

import java.math.BigDecimal;

/** Interfejs strategii wysyłki z jedną implementacją. */
interface ShippingStrategy {
    String ship(String orderId, String address, BigDecimal weightKg);
}
