package pl.training.workshop.m4.s03_inline;

import java.util.ArrayList;
import java.util.List;

/**
 * Koszyk z identyfikatorami produktów ({@code List<Integer>}, kolejność dodania, powtórzenia dozwolone).
 * Kontrakt sceny - nie zmieniaj. Zwraca wewnętrzną listę, jak stary kod (hermetyzacja kolekcji to 4.8).
 */
public final class Cart {
    private final List<Integer> productIds;

    public Cart(List<Integer> productIds) {
        this.productIds = new ArrayList<>(productIds);
    }

    public List<Integer> productIds() {
        return productIds;
    }
}
