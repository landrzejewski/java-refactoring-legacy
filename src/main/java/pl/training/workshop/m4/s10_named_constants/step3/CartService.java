package pl.training.workshop.m4.s10_named_constants.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m4.s10_named_constants.CartItem;
import pl.training.workshop.m4.s10_named_constants.CartPricing;
import pl.training.workshop.m4.s10_named_constants.CartQuote;

/**
 * Krok 3: współczynnik rabatu jako stała {@code BigDecimal} z literału tekstowego. {@code BigDecimal.valueOf(0.95)}
 * dawał dokładnie 0.95 (przez {@code Double.toString}), więc {@code new BigDecimal("0.95")} zachowuje wynik.
 * {@code new BigDecimal(0.95)} dałby binarne przybliżenie 0.9499999... i inną kwotę po zaokrągleniu.
 */
public class CartService implements CartPricing {

    private static final String STATUS_NEW = "NEW";
    private static final String STATUS_PAID = "PAID";
    private static final int MAX_CART_LINES = 10;
    private static final int WHOLESALE_MIN_ITEMS = 10;
    private static final BigDecimal WHOLESALE_PRICE_FACTOR = new BigDecimal("0.95");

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
            total = total.multiply(WHOLESALE_PRICE_FACTOR).setScale(2, RoundingMode.HALF_UP);
            BigDecimal percent = BigDecimal.ONE.subtract(WHOLESALE_PRICE_FACTOR).multiply(BigDecimal.valueOf(100));
            return new CartQuote(total, "rabat hurtowy " + percent.stripTrailingZeros().toPlainString() + "%");
        }
        return new CartQuote(total, "");
    }
}
