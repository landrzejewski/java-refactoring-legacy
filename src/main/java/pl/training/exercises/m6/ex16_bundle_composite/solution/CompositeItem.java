package pl.training.exercises.m6.ex16_bundle_composite.solution;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import pl.training.exercises.m6.ex16_bundle_composite.CartItem;

/**
 * Wyodrębniony Kompozyt: jedna lista składników, jedno {@code add} i jedno sumowanie cen składników.
 *
 * <p>{@code children()} zwraca widok tylko do odczytu - podklasy same decydują, co pokazać klientom
 * (zestaw: kopię, zestaw prezentowy: widok), bo tak działały przed zmianą. Reguły ceny zostają w podklasach.
 */
public abstract class CompositeItem implements CartItem {
    private final List<CartItem> children = new ArrayList<>();

    public void add(CartItem item) {
        children.add(Objects.requireNonNull(item, "item"));
    }

    protected List<CartItem> children() {
        return Collections.unmodifiableList(children);
    }

    protected BigDecimal childrenTotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItem child : children) {
            sum = sum.add(child.price());
        }
        return sum;
    }
}
