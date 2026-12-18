package pl.training.workshop.m4.s10_named_constants.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m4.s10_named_constants.CartItem;
import pl.training.workshop.m4.s10_named_constants.CartPricing;
import pl.training.workshop.m4.s10_named_constants.CartQuote;

/**
 * Start: wycena koszyka. Dwie dziesiątki wyrażają dwie różne decyzje (limit pozycji w koszyku i próg
 * rabatu hurtowego od liczby sztuk), współczynnik rabatu jest zapisany dwa razy jako {@code double},
 * a statusy to teksty.
 */
public class CartService implements CartPricing {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartService() {
    }

    @Override
    public CartQuote quote(String status, List<CartItem> items) {
        if ("PAID".equals(status)) {
            throw new IllegalStateException("koszyk jest opłacony, ceny są zamrożone");
        }
        if (!"NEW".equals(status)) {
            throw new IllegalArgumentException("nieznany status koszyka: " + status);
        }
        if (items.size() > 10) {
            throw new IllegalStateException("koszyk może mieć najwyżej 10 pozycji");
        }
        int itemCount = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            itemCount += item.quantity();
            total = total.add(item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        if (itemCount >= 10) {
            total = total.multiply(BigDecimal.valueOf(0.95)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal percent = BigDecimal.ONE.subtract(BigDecimal.valueOf(0.95)).multiply(BigDecimal.valueOf(100));
            return new CartQuote(total, "rabat hurtowy " + percent.stripTrailingZeros().toPlainString() + "%");
        }
        return new CartQuote(total, "");
    }
}
