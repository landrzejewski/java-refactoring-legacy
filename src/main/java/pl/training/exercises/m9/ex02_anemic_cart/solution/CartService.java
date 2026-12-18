package pl.training.exercises.m9.ex02_anemic_cart.solution;

/** Strona produktu: mówi koszykowi, co dodać. Reguły są w {@link Cart#add}. */
public class CartService {

    public void addFromProductPage(Cart cart, String sku, int quantity) {
        cart.add(sku, quantity);
    }
}
