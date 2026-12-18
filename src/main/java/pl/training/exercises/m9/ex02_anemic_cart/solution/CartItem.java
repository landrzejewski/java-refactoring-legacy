package pl.training.exercises.m9.ex02_anemic_cart.solution;

/** Pozycja koszyka: produkt i liczba sztuk. Liczbę sztuk zmienia tylko {@link Cart}. */
public class CartItem {
    private final String sku;
    private int quantity;

    CartItem(String sku, int quantity) {
        this.sku = sku;
        this.quantity = quantity;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
