package pl.training.workshop.m8.s03_preparatory.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;

import pl.training.workshop.m8.s03_preparatory.Cart;
import pl.training.workshop.m8.s03_preparatory.CartLine;
import pl.training.workshop.m8.s03_preparatory.Pricing;

/**
 * Commit 3 (nowa funkcja): łatwa zmiana po przygotowaniu. Cała różnica jest w {@link DiscountRules}.
 */
public class CheckoutPricing implements Pricing {
    private final Clock clock;

    private CheckoutPricing(Clock clock) {
        this.clock = clock;
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static CheckoutPricing create(Clock clock) {
        return new CheckoutPricing(clock);
    }

    @Override
    public BigDecimal total(Cart cart) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartLine line : cart.lines()) {
            subtotal = subtotal.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        LocalDate orderDate = LocalDate.now(clock);
        return DiscountRules.apply(cart, subtotal, orderDate).setScale(2, RoundingMode.HALF_UP);
    }
}
