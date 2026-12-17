package pl.training.exercises.m3.ex03_shop_checkout.solution.domain;

import java.math.BigDecimal;

public record Product(String sku, String name, BigDecimal price) {
}
