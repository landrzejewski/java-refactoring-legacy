package pl.training.exercises.m9.ex02_anemic_cart.start;

/** Pozycja koszyka: produkt i liczba sztuk. */
public class CartItem {
    private final String sku;
    private int quantity;

    public CartItem(String sku, int quantity) {
        this.sku = sku;
        this.quantity = quantity;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
