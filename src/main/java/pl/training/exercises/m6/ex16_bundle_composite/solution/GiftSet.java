package pl.training.exercises.m6.ex16_bundle_composite.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m6.ex16_bundle_composite.CartItem;

/**
 * Zestaw prezentowy. Reguła „każdy SKU raz” to reguła tej klasy, więc {@code add} jest jawnie nadpisane,
 * a nie przeniesione do nadklasy. Getter zostaje widokiem, jak przed zmianą.
 */
public class GiftSet extends CompositeItem {
    static final BigDecimal WRAPPING = new BigDecimal("9.90");

    private final String name;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public GiftSet(String name) {
        this.name = name;
    }

    @Override
    public void add(CartItem item) {
        if (item != null && children().stream().anyMatch(existing -> existing.sku().equals(item.sku()))) {
            return; // w zestawie prezentowym każdy produkt występuje raz
        }
        super.add(item); // null: ten sam NPE "item" co przed zmianą
    }

    public List<CartItem> contents() {
        return children();
    }

    @Override
    public String sku() {
        return "GIFT:" + name;
    }

    @Override
    public BigDecimal price() {
        return childrenTotal().add(WRAPPING);
    }
}
