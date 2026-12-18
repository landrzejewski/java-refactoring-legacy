package pl.training.workshop.m6.s13_one_many;

import java.math.BigDecimal;

/** Produkt katalogu sklepu. Wspólny dla wszystkich wariantów sceny. */
public record Product(String sku, String name, String color, BigDecimal price, boolean available) {
    /** Krótki opis, żeby komunikaty asercji pokazywały listy SKU, a nie całe rekordy. */
    @Override
    public String toString() {
        return sku;
    }
}
