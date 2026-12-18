package pl.training.exercises.m6.ex16_bundle_composite.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.exercises.m6.ex16_bundle_composite.CartItem;

/** Zestaw produktów z rabatem 10%. Zarządzanie składnikami dziedziczy z {@link CompositeItem}. */
public class ProductBundle extends CompositeItem {
    static final BigDecimal BUNDLE_FACTOR = new BigDecimal("0.90");

    private final String name;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ProductBundle(String name) {
        this.name = name;
    }

    /** Kopia, jak przed zmianą. */
    public List<CartItem> components() {
        return List.copyOf(children());
    }

    @Override
    public String sku() {
        return "BUNDLE:" + name;
    }

    @Override
    public BigDecimal price() {
        return childrenTotal().multiply(BUNDLE_FACTOR).setScale(2, RoundingMode.HALF_UP);
    }
}
