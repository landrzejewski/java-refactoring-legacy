package pl.training.workshop.m8.s03_preparatory.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;

import pl.training.workshop.m8.s03_preparatory.Cart;
import pl.training.workshop.m8.s03_preparatory.CartLine;
import pl.training.workshop.m8.s03_preparatory.Pricing;

/**
 * Start: kwota koszyka z regułami rabatów wpisanymi w środek metody. Marketing chce rabatu „-10% w Black
 * Friday”. Reguła potrzebuje daty zamówienia, a ta nie dociera do miejsca, w którym liczy się rabaty.
 */
public class CheckoutPricing implements Pricing {

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. Zegar jest jeszcze nieużywany. */
    public static CheckoutPricing create(Clock clock) {
        return new CheckoutPricing();
    }

    @Override
    public BigDecimal total(Cart cart) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartLine line : cart.lines()) {
            subtotal = subtotal.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        BigDecimal total = subtotal;
        if ("WELCOME10".equals(cart.coupon())) {
            total = total.multiply(new BigDecimal("0.90"));
        }
        if (subtotal.compareTo(new BigDecimal("300.00")) >= 0) {
            total = total.subtract(new BigDecimal("20.00"));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
