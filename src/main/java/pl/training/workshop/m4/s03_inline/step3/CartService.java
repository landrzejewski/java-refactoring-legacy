package pl.training.workshop.m4.s03_inline.step3;

import pl.training.workshop.m4.s03_inline.Cart;
import pl.training.workshop.m4.s03_inline.CartLine;
import pl.training.workshop.m4.s03_inline.CartOperations;

/**
 * Krok 3: zmienna {@code productId} wklejona z zachowaniem typu.
 *
 * <p>{@code line.productId()} zwraca {@code int}. Wklejone wprost wybrałoby {@code remove(int index)} i usunęło
 * element o tym indeksie. Zmienna typu {@code Integer} wybierała {@code remove(Object)}, czyli usuwała produkt
 * o tym identyfikatorze. {@code Integer.valueOf} zachowuje ten wybór jawnie.
 */
public class CartService implements CartOperations {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartService() {
    }

    @Override
    public void removeLine(Cart cart, CartLine line) {
        cart.productIds().remove(Integer.valueOf(line.productId()));
    }
}
