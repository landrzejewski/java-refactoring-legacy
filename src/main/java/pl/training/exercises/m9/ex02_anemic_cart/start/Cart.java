package pl.training.exercises.m9.ex02_anemic_cart.start;

import java.util.ArrayList;
import java.util.List;

/**
 * Start: koszyk anemiczny. Same pola i gettery, a {@link #getItems()} oddaje wewnętrzną listę.
 * Regułę „maks. 10 sztuk jednego produktu” zna tylko {@link CartService}. {@link WishlistService} omija ją przez
 * {@code getItems().add(...)} i przy okazji tworzy drugą pozycję tego samego produktu.
 */
public class Cart {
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

    public List<CartItem> getItems() {
        return items;
    }
}
