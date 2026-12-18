package pl.training.workshop.m4.s10_named_constants.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m4.s10_named_constants.CartItem;
import pl.training.workshop.m4.s10_named_constants.CartPricing;
import pl.training.workshop.m4.s10_named_constants.CartQuote;

/**
 * Krok 2: dwie dziesiątki, dwie stałe. Limit pozycji w koszyku (decyzja techniczna: wydajność strony
 * koszyka) i próg rabatu hurtowego (decyzja działu sprzedaży) mają dziś tę samą wartość przypadkiem.
 * Wspólna stała połączyłaby reguły, które zmieniają się z różnych powodów.
 */
public class CartService implements CartPricing {

    private static final String STATUS_NEW = "NEW";
    private static final String STATUS_PAID = "PAID";
    private static final int MAX_CART_LINES = 10;
    private static final int WHOLESALE_MIN_ITEMS = 10;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartService() {
    }

    @Override
    public CartQuote quote(String status, List<CartItem> items) {
        if (STATUS_PAID.equals(status)) {
            throw new IllegalStateException("koszyk jest opłacony, ceny są zamrożone");
        }
        if (!STATUS_NEW.equals(status)) {
            throw new IllegalArgumentException("nieznany status koszyka: " + status);
        }
        if (items.size() > MAX_CART_LINES) {
            throw new IllegalStateException("koszyk może mieć najwyżej " + MAX_CART_LINES + " pozycji");
        }
        int itemCount = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            itemCount += item.quantity();
            total = total.add(item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        if (itemCount >= WHOLESALE_MIN_ITEMS) {
            total = total.multiply(BigDecimal.valueOf(0.95)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal percent = BigDecimal.ONE.subtract(BigDecimal.valueOf(0.95)).multiply(BigDecimal.valueOf(100));
            return new CartQuote(total, "rabat hurtowy " + percent.stripTrailingZeros().toPlainString() + "%");
        }
        return new CartQuote(total, "");
    }
}
