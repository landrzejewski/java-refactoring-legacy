package pl.training.exercises.m6.ex16_bundle_composite;

import java.math.BigDecimal;

/** Pojedynczy produkt - liść. Kontrakt ćwiczenia: nie zmieniaj. */
public record Product(String sku, BigDecimal price) implements CartItem {
    public static Product of(String sku, String price) {
        return new Product(sku, new BigDecimal(price));
    }
}
