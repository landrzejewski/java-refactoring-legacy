package pl.training.exercises.m9.ex02_anemic_cart.start;

/** Lista życzeń: przenosi produkt do koszyka bez sprawdzania reguł i bez łączenia pozycji. */
public class WishlistService {

    public void moveToCart(Cart cart, String sku, int quantity) {
        cart.getItems().add(new CartItem(sku, quantity));
    }
}
