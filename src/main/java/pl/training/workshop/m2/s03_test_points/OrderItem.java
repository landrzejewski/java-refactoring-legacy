package pl.training.workshop.m2.s03_test_points;

import java.math.BigDecimal;

/** Pozycja zamówienia z kategorią podatkową. Nie zmieniaj. */
public record OrderItem(String sku, String category, int quantity, BigDecimal unitNet) {
}
