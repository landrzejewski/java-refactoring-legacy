package pl.training.workshop.m7.s04_remove_duplication.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m7.s04_remove_duplication.CartLine;
import pl.training.workshop.m7.s04_remove_duplication.Checkout;

/**
 * Krok 4: aplikacja mobilna świadomie NIE korzysta jeszcze z {@code VolumeDiscount}.
 * Zaokrąglenie HALF_EVEN to różnica o nieznanym statusie (slajd 7.4): nie wiadomo, czy to błąd, czy wymóg.
 * Rozstrzyga właściciel reguły (dział finansów). Ujednolicenie byłoby zmianą zachowania - osobny commit
 * z testem, który zmienia przypięty wynik 9,60 zł na 9,59 zł.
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
            // HALF_EVEN: decyduje właściciel reguły - nie ujednolicać przy okazji
            amount = amount.subtract(amount.multiply(RATE).setScale(2, RoundingMode.HALF_EVEN));
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
