package pl.training.workshop.m6.s06_decorator;

import java.math.BigDecimal;

/** Produkt z katalogu. Wspólny dla wszystkich wariantów sceny. */
public record Product(String sku, String name, BigDecimal price) {
}
