package pl.training.exercises.m8.ex01c_payment_plan;

import java.math.BigDecimal;

/** Zamówienie do opłacenia. {@code country} to kod kraju karty. */
public record Order(String orderId, String customerId, BigDecimal amount, String country) {
}
