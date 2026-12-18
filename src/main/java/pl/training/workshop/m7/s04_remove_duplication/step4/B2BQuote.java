package pl.training.workshop.m7.s04_remove_duplication.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Krok 4: B2B korzysta ze wspólnej reguły. Opłata kanału to celowa różnica - zostaje jawnie tutaj,
 * po rabacie, a nie jako parametr {@link VolumeDiscount}.
 */
public class B2BQuote implements Checkout {
    private static final BigDecimal CHANNEL_FEE = new BigDecimal("2.00"); // celowa różnica: tylko kanał B2B

    @Override
    public BigDecimal total(List<CartLine> lines) {
        BigDecimal amount = BigDecimal.ZERO;
        int quantity = 0;
        for (CartLine line : lines) {
            amount = amount.add(line.price().multiply(BigDecimal.valueOf(line.quantity())));
            quantity += line.quantity();
        }
        return VolumeDiscount.apply(amount, quantity).add(CHANNEL_FEE).setScale(2, RoundingMode.HALF_UP);
    }
}
