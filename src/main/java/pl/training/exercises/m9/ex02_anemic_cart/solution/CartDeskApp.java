package pl.training.exercises.m9.ex02_anemic_cart.solution;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m9.ex02_anemic_cart.CartDesk;

/** Składa usługi koszyka. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class CartDeskApp implements CartDesk {
    private final Map<String, Cart> carts = new HashMap<>();
    private final CartService cartService = new CartService();
    private final WishlistService wishlist = new WishlistService();
    private int sequence;

    @Override
    public String newCart(String customerId) {
        sequence++;
        String id = "K-" + sequence;
        carts.put(id, new Cart(id, customerId));
        return id;
    }

    @Override
    public void addFromProductPage(String cartId, String sku, int quantity) {
        cartService.addFromProductPage(find(cartId), sku, quantity);
    }

    @Override
    public void moveFromWishlist(String cartId, String sku, int quantity) {
        wishlist.moveToCart(find(cartId), sku, quantity);
    }

    @Override
    public int quantityOf(String cartId, String sku) {
        int total = 0;
        for (CartItem item : find(cartId).getItems()) {
            if (item.getSku().equals(sku)) {
                total += item.getQuantity();
            }
        }
        return total;
    }

    @Override
    public int lineCount(String cartId) {
        return find(cartId).getItems().size();
    }

    @Override
    public List<?> exposedItems(String cartId) {
        return find(cartId).getItems();
    }

    private Cart find(String cartId) {
        Cart cart = carts.get(cartId);
        if (cart == null) {
            throw new IllegalArgumentException("unknown cart " + cartId);
        }
        return cart;
    }
}
