package pl.training.workshop.m6.s13_one_many;

import java.math.BigDecimal;

/** Specyfikacja liść: cena ściśle poniżej limitu. Produkt w cenie równej limitowi NIE spełnia specyfikacji. */
public record PriceBelow(BigDecimal limit) implements Spec {
    @Override
    public boolean isSatisfiedBy(Product product) {
        return product.price().compareTo(limit) < 0;
    }
}
