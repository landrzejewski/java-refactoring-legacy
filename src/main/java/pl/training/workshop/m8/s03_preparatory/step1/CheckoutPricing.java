package pl.training.workshop.m8.s03_preparatory.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;

import pl.training.workshop.m8.s03_preparatory.Cart;
import pl.training.workshop.m8.s03_preparatory.CartLine;
import pl.training.workshop.m8.s03_preparatory.Pricing;

/**
 * Commit 1 (refaktoryzacja przygotowawcza): reguły rabatów w {@link DiscountRules}. Testy bez zmian.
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
        return DiscountRules.apply(cart, subtotal).setScale(2, RoundingMode.HALF_UP);
    }
}
