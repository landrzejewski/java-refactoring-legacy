package pl.training.workshop.m7.s04_remove_duplication.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Krok 1: „razy 5, przez 100” zamienione na „razy 0,05 i zaokrąglenie do grosza”, {@code !(units < 10)}
 * na {@code quantity >= 10}. Wyniki bez zmian. Opłata kanału stoi osobno, po regule rabatu.
 */
public class B2BQuote implements Checkout {
    private static final BigDecimal RATE = new BigDecimal("0.05");
    private static final BigDecimal CHANNEL_FEE = new BigDecimal("2.00"); // celowa różnica: tylko kanał B2B

    @Override
    public BigDecimal total(List<CartLine> lines) {
        BigDecimal amount = BigDecimal.ZERO;
        int quantity = 0;
        for (CartLine line : lines) {
            amount = amount.add(line.price().multiply(BigDecimal.valueOf(line.quantity())));
            quantity += line.quantity();
        }
        if (quantity >= 10) {
            amount = amount.subtract(amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP));
        }
        return amount.add(CHANNEL_FEE).setScale(2, RoundingMode.HALF_UP);
    }
}
