package pl.training.workshop.m7.s04_remove_duplication.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/** Krok 3: reguła wydzielona do {@link VolumeDiscount}, sklep internetowy przełączony jako pierwszy. */
public class WebCheckout implements Checkout {

    @Override
    public BigDecimal total(List<CartLine> lines) {
        BigDecimal amount = BigDecimal.ZERO;
        int quantity = 0;
        for (CartLine line : lines) {
            amount = amount.add(line.price().multiply(BigDecimal.valueOf(line.quantity())));
            quantity += line.quantity();
        }
        return VolumeDiscount.apply(amount, quantity).setScale(2, RoundingMode.HALF_UP);
    }
}
