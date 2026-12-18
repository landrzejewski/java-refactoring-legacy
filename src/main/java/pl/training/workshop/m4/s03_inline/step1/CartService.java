package pl.training.workshop.m4.s03_inline.step1;

import pl.training.workshop.m4.s03_inline.Cart;
import pl.training.workshop.m4.s03_inline.CartLine;
import pl.training.workshop.m4.s03_inline.CartOperations;

/**
 * Start: zmienna {@code productId} wygląda na zbędną. Ale jej zadeklarowany typ {@code Integer} decyduje,
 * którą wersję przeciążonego {@code List.remove} wybierze kompilator.
 */
public class CartService implements CartOperations {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartService() {
    }

    @Override
    public void removeLine(Cart cart, CartLine line) {
        Integer productId = line.productId();
        cart.productIds().remove(productId);
    }
}
