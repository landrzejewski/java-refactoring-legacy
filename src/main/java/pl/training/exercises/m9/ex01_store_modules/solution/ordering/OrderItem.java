package pl.training.exercises.m9.ex01_store_modules.solution.ordering;

import java.math.BigDecimal;

/** Pozycja z nazwą i ceną zapamiętanymi w chwili zamówienia. */
record OrderItem(String sku, String name, int quantity, BigDecimal unitPrice) {

    BigDecimal value() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
