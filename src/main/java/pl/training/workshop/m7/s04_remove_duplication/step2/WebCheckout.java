package pl.training.workshop.m7.s04_remove_duplication.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Krok 2 - ŚWIADOMA ZMIANA ZACHOWANIA, nie refaktoryzacja: {@code double} zastąpione przez {@code BigDecimal}.
 * Dla koszyka 7 x 9,90 + 3 x 10,20 (99,90 zł) suma w {@code double} wynosi 99,89999..., więc 5% rabatu
 * wychodziło 4,99 zamiast 5,00, a klient płacił 94,91 zamiast 94,90. Decyzję podjął właściciel reguły,
 * zmiana idzie osobnym commitem z testem opisującym nowy wynik.
 */
public class WebCheckout implements Checkout {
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
            amount = amount.subtract(amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP));
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
