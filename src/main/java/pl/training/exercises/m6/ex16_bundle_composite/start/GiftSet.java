package pl.training.exercises.m6.ex16_bundle_composite.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import pl.training.exercises.m6.ex16_bundle_composite.CartItem;

/**
 * Zestaw prezentowy: suma składników plus opłata za pakowanie.
 * Sam zarządza listą, ale inaczej niż {@code ProductBundle}: ten sam SKU dodany drugi raz jest pomijany,
 * a getter zwraca WIDOK tylko do odczytu (widzi późniejsze zmiany), a nie kopię.
 */
public class GiftSet implements CartItem {
    static final BigDecimal WRAPPING = new BigDecimal("9.90");

    private final String name;
    private final List<CartItem> contents = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public GiftSet(String name) {
        this.name = name;
    }

    public void add(CartItem item) {
        Objects.requireNonNull(item, "item");
        for (CartItem existing : contents) {
            if (existing.sku().equals(item.sku())) {
                return; // w zestawie prezentowym każdy produkt występuje raz
            }
        }
        contents.add(item);
    }

    public List<CartItem> contents() {
        return Collections.unmodifiableList(contents);
    }

    @Override
    public String sku() {
        return "GIFT:" + name;
    }

    @Override
    public BigDecimal price() {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItem item : contents) {
            sum = sum.add(item.price());
        }
        return sum.add(WRAPPING);
    }
}
