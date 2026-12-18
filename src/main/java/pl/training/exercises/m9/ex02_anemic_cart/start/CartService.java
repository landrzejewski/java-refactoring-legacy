package pl.training.exercises.m9.ex02_anemic_cart.start;

/** Strona produktu: jedyne wejście, które pilnuje reguł koszyka. */
public class CartService {

    public void addFromProductPage(Cart cart, String sku, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        CartItem existing = null;
        for (CartItem item : cart.getItems()) {
            if (item.getSku().equals(sku)) {
                existing = item;
            }
        }
        int newQuantity = (existing == null ? 0 : existing.getQuantity()) + quantity;
        if (newQuantity > 10) {
            throw new IllegalArgumentException("max 10 units of " + sku + " per cart");
        }
        if (existing == null) {
            cart.getItems().add(new CartItem(sku, quantity));
        } else {
            existing.setQuantity(newQuantity);
        }
    }
}
