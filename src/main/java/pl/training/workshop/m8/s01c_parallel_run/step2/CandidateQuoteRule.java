package pl.training.workshop.m8.s01c_parallel_run.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m8.s01c_parallel_run.Cart;
import pl.training.workshop.m8.s01c_parallel_run.CartLine;

/**
 * Nowa reguła wyceny napisana przez drugi zespół na podstawie regulaminu („rabat 5% od 10 sztuk”).
 * Gotowa, przetestowana na przykładach autorów i jeszcze nigdzie nieużywana. Czy daje te same wyniki co
 * stary kod na prawdziwym ruchu - tego nikt nie wie.
 */
final class CandidateQuoteRule {
    private static final BigDecimal QUANTITY_DISCOUNT = new BigDecimal("0.95");

    BigDecimal total(Cart cart) {
        if (cart.lines().stream().anyMatch(line -> line.sku().startsWith("GIFT-"))) {
            throw new UnsupportedOperationException("gift cards not supported yet");
        }
        BigDecimal total = cart.lines().stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int items = cart.lines().stream().mapToInt(CartLine::quantity).sum();
        if (items >= 10) {
            total = total.multiply(QUANTITY_DISCOUNT);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
