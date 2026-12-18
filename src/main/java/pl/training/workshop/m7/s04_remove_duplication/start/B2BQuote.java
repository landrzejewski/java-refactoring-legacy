package pl.training.workshop.m7.s04_remove_duplication.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Oferta dla firm. Ten sam rabat ilościowy (liczony „razy 5, przez 100”) i do tego opłata kanału B2B
 * 2,00 zł za obsługę oferty. Punkt wejścia: konstruktor bezargumentowy - nie zmieniaj.
 */
public class B2BQuote implements Checkout {

    @Override
    public BigDecimal total(List<CartLine> lines) {
        BigDecimal amount = BigDecimal.ZERO;
        int units = 0;
        for (CartLine line : lines) {
            amount = amount.add(line.price().multiply(new BigDecimal(line.quantity())));
            units = units + line.quantity();
        }
        if (!(units < 10)) {
            amount = amount.subtract(amount.multiply(BigDecimal.valueOf(5))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }
        amount = amount.add(new BigDecimal("2.00")); // opłata za obsługę oferty B2B
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
