package pl.training.exercises.m9.ex02_anemic_cart.solution;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Rozwiązanie: koszyk z zachowaniem. {@link #add} pilnuje reguł przy każdym wejściu, łączy pozycje tego samego
 * produktu i zmienia stan dopiero po wszystkich sprawdzeniach. {@link #getItems()} zwraca widok tylko do odczytu.
 */
public class Cart {
    private static final int MAX_UNITS_PER_PRODUCT = 10;

    private final String id;
    private final String customerId;
    private final List<CartItem> items = new ArrayList<>();

    public Cart(String id, String customerId) {
        this.id = id;
        this.customerId = customerId;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    /** Dodaje sztuki produktu. Limit dotyczy łącznej liczby sztuk produktu, nie pojedynczego dodania. */
    public void add(String sku, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        Optional<CartItem> existing = itemOf(sku);
        int newQuantity = existing.map(CartItem::getQuantity).orElse(0) + quantity;
        if (newQuantity > MAX_UNITS_PER_PRODUCT) {
            throw new IllegalArgumentException("max " + MAX_UNITS_PER_PRODUCT + " units of " + sku + " per cart");
        }
        existing.ifPresentOrElse(item -> item.setQuantity(newQuantity), () -> items.add(new CartItem(sku, quantity)));
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    private Optional<CartItem> itemOf(String sku) {
        return items.stream().filter(item -> item.getSku().equals(sku)).findFirst();
    }
}
