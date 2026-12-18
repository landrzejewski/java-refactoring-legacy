package pl.training.exercises.m6.ex16_bundle_composite.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import pl.training.exercises.m6.ex16_bundle_composite.CartItem;

/**
 * Zestaw produktów („telefon + etui + ładowarka”) z rabatem 10% od sumy składników.
 * Sam zarządza listą: przyjmuje powtórzenia (dwa kable to dwie pozycje), getter zwraca KOPIĘ.
 */
public class ProductBundle implements CartItem {
    static final BigDecimal BUNDLE_FACTOR = new BigDecimal("0.90");

    private final String name;
    private final List<CartItem> components = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ProductBundle(String name) {
        this.name = name;
    }

    public void add(CartItem item) {
        components.add(Objects.requireNonNull(item, "item"));
    }

    public List<CartItem> components() {
        return List.copyOf(components);
    }

    @Override
    public String sku() {
        return "BUNDLE:" + name;
    }

    @Override
    public BigDecimal price() {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItem component : components) {
            sum = sum.add(component.price());
        }
        return sum.multiply(BUNDLE_FACTOR).setScale(2, RoundingMode.HALF_UP);
    }
}
