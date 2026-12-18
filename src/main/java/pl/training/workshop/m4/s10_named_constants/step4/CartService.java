package pl.training.workshop.m4.s10_named_constants.step4;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m4.s10_named_constants.CartItem;
import pl.training.workshop.m4.s10_named_constants.CartPricing;
import pl.training.workshop.m4.s10_named_constants.CartQuote;

/**
 * Krok 4: próg i współczynnik rabatu hurtowego przeniesione do {@link WholesalePolicy}, klasy tej reguły.
 * W {@code CartService} zostały statusy i limit koszyka: decyzje, które dotyczą samego koszyka.
 */
public class CartService implements CartPricing {

    private static final String STATUS_NEW = "NEW";
    private static final String STATUS_PAID = "PAID";
    private static final int MAX_CART_LINES = 10;

    private final WholesalePolicy wholesale = new WholesalePolicy();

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
        if (wholesale.appliesTo(itemCount)) {
            return new CartQuote(wholesale.apply(total), wholesale.note());
        }
        return new CartQuote(total, "");
    }
}
