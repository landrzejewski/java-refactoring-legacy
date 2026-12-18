package pl.training.workshop.m7.s04_remove_duplication.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Krok 1: strumień zamieniony na pętlę, {@code > 9} na {@code >= 10}, nazwy jak w pozostałych kanałach.
 * Wyniki bez zmian. Jedyną różnicą względem reguły z B2B jest teraz HALF_EVEN - widać ją gołym okiem.
 */
public class MobileCheckout implements Checkout {
    private static final BigDecimal RATE = new BigDecimal("0.05");

    @Override
    public BigDecimal total(List<CartLine> lines) {
        BigDecimal amount = BigDecimal.ZERO;
        int quantity = 0;
        for (CartLine line : lines) {
            amount = amount.add(line.price().multiply(BigDecimal.valueOf(line.quantity())));
            quantity += line.quantity();
        }
        if (quantity >= 10) {
            amount = amount.subtract(amount.multiply(RATE).setScale(2, RoundingMode.HALF_EVEN));
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
