package pl.training.workshop.m7.s04_remove_duplication.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Aplikacja mobilna. Ta sama reguła rabatu ilościowego, ale zapisana strumieniem, z warunkiem
 * {@code > 9} i zaokrągleniem HALF_EVEN. Punkt wejścia: konstruktor bezargumentowy - nie zmieniaj.
 */
public class MobileCheckout implements Checkout {

    @Override
    public BigDecimal total(List<CartLine> lines) {
        BigDecimal value = lines.stream()
                .map(l -> l.price().multiply(BigDecimal.valueOf(l.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int pieces = lines.stream().mapToInt(CartLine::quantity).sum();
        if (pieces > 9) {
            BigDecimal rebate = value.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_EVEN);
            value = value.subtract(rebate);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
