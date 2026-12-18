package pl.training.exercises.m9.ex01_free_shipping_boundary;

import java.math.BigDecimal;

/** Podsumowanie zamówienia pokazywane klientowi przed płatnością. */
public record OrderSummary(BigDecimal goodsValue, BigDecimal shippingFee, BigDecimal total) {
}
