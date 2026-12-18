package pl.training.exercises.m9.ex02_anemic_cart.solution;

/**
 * Lista życzeń: przenosi produkt do koszyka przez {@link Cart#add}. To zmiana zachowania względem start
 * (limit i łączenie pozycji obowiązują także tutaj) - osobny commit i osobny test.
 */
public class WishlistService {

    public void moveToCart(Cart cart, String sku, int quantity) {
        cart.add(sku, quantity);
    }
}
